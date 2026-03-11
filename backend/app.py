from flask import Flask, request, jsonify
from flask_mysqldb import MySQL
from flask_cors import CORS
from flask_mail import Mail, Message
import smtplib
import socket

app = Flask(__name__)
CORS(app)

# -------------------------
# MySQL Config
# -------------------------
app.config['MYSQL_HOST'] = 'localhost'
app.config['MYSQL_USER'] = 'root'
app.config['MYSQL_PASSWORD'] = ''
app.config['MYSQL_DB'] = 'anaesthesia'
mysql = MySQL(app)

# -------------------------
# EMAIL CONFIG
# -------------------------
app.config['MAIL_SERVER'] = 'smtp.gmail.com'
app.config['MAIL_PORT'] = 465
app.config['MAIL_USE_TLS'] = False
app.config['MAIL_USE_SSL'] = True
app.config['MAIL_USERNAME'] = 'shaheeds894@gmail.com'
app.config['MAIL_PASSWORD'] = 'aemktrzgkulnytqb'
app.config['MAIL_DEFAULT_SENDER'] = 'shaheeds894@gmail.com'
app.config['MAIL_MAX_EMAILS'] = None
app.config['MAIL_SUPPRESS_SEND'] = False
app.config['MAIL_ASCII_ATTACHMENTS'] = False

mail = Mail(app)

# -------------------------
# FORGOT PASSWORD
# -------------------------
@app.route('/forgot-password/send-password', methods=['POST'])
def send_password():
    data = request.get_json() or {}
    email = data.get('email')

    if not email:
        return jsonify({
            "status": False,
            "message": "Email is required"
        }), 400

    cur = mysql.connection.cursor()
    cur.execute("SELECT password FROM users WHERE email=%s", (email,))
    user = cur.fetchone()
    cur.close()

    if not user:
        return jsonify({
            "status": False,
            "message": "Email not registered"
        }), 404

    msg = Message(
        subject="Anaesthesia App Password Recovery",
        recipients=[email],
        body=f"Your password is: {user[0]}"
    )

    try:
        mail.connect()
        mail.send(msg)

        return jsonify({
            "status": True,
            "message": "Password sent successfully"
        }), 200

    except (smtplib.SMTPException, socket.timeout, OSError) as e:
        return jsonify({
            "status": False,
            "message": "Failed to send email",
            "details": str(e)
        }), 500


# ============================================================
# HELPER FUNCTION: AUDIT LOGGING
# ============================================================
def add_audit_log(user_id, action_description):
    """Helper function to log audit events"""
    try:
        cur = mysql.connection.cursor()
        cur.execute("""
            INSERT INTO audit_logs(user_id, action_description)
            VALUES(%s, %s)
        """, (user_id, action_description))
        mysql.connection.commit()
        cur.close()
    except Exception as e:
        print(f"Error logging audit: {str(e)}")


# -------------------------
# REGISTER
# -------------------------
@app.route('/api/register', methods=['POST'])
def register():
    data = request.get_json() or {}

    full_name = data.get('full_name')
    email = data.get('email')
    password = data.get('password')
    confirm_password = data.get('confirm_password')
    role = data.get('role')

    admin_id = data.get('admin_id')
    nurse_id = data.get('nurse_id')
    anaesthetist_id = data.get('anaesthetist_id')
    hospital_code = data.get('hospital_code')
    admin_setup_code = data.get('admin_setup_code')

    if not all([full_name, email, password, confirm_password, role]):
        return jsonify({"error": "Missing required fields"}), 400

    if password != confirm_password:
        return jsonify({"error": "Passwords do not match"}), 400

    if role not in ['ADMIN', 'NURSE', 'ANAESTHETIST']:
        return jsonify({"error": "Invalid role"}), 400

    status = "PENDING"

    if role == "ADMIN":
        if not admin_id or not hospital_code or not admin_setup_code:
            return jsonify({
                "error": "admin_id, hospital_code and admin_setup_code are required"
            }), 400

        # if admin_setup_code != "ADMIN123":
        #    return jsonify({"error": "Invalid admin setup code"}), 403

        status = "ACTIVE"

    elif role == "NURSE":
        if not nurse_id or not hospital_code:
            return jsonify({"error": "nurse_id and hospital_code are required"}), 400

    elif role == "ANAESTHETIST":
        if not anaesthetist_id or not hospital_code:
            return jsonify({"error": "anaesthetist_id and hospital_code are required"}), 400

    cur = mysql.connection.cursor()

    try:
        cur.execute("SELECT email FROM users WHERE email=%s", (email,))
        if cur.fetchone():
            return jsonify({"error": "Email already registered"}), 409

        if admin_id:
            cur.execute("SELECT admin_id FROM users WHERE admin_id=%s", (admin_id,))
            if cur.fetchone():
                return jsonify({"error": "admin_id already exists"}), 409

        if nurse_id:
            cur.execute("SELECT nurse_id FROM users WHERE nurse_id=%s", (nurse_id,))
            if cur.fetchone():
                return jsonify({"error": "nurse_id already exists"}), 409

        if anaesthetist_id:
            cur.execute("SELECT anaesthetist_id FROM users WHERE anaesthetist_id=%s", (anaesthetist_id,))
            if cur.fetchone():
                return jsonify({"error": "anaesthetist_id already exists"}), 409

        cur.execute("""
            INSERT INTO users
            (full_name, email, password, role, status, admin_id, nurse_id, anaesthetist_id, hospital_code, admin_setup_code)
            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
        """, (
            full_name,
            email,
            password,
            role,
            status,
            admin_id,
            nurse_id,
            anaesthetist_id,
            hospital_code,
            admin_setup_code
        ))

        mysql.connection.commit()
        user_id = cur.lastrowid

    except Exception as e:
        mysql.connection.rollback()
        return jsonify({"error": str(e)}), 500

    finally:
        cur.close()

    if role == "ADMIN":
        add_audit_log(user_id, "Admin account created")
        return jsonify({"message": "Admin account created successfully"}), 201

    return jsonify({"message": "User Registered. Waiting for Admin Approval"}), 201


# -------------------------
# LOGIN
# -------------------------
@app.route('/api/login', methods=['POST'])
def login():
    data = request.get_json() or {}
    email = data.get('email')
    password = data.get('password')

    cur = mysql.connection.cursor()
    cur.execute("""
        SELECT id, full_name, password, role, status
        FROM users
        WHERE email=%s
    """, (email,))
    user = cur.fetchone()
    cur.close()

    if not user:
        return jsonify({"error": "Invalid Credentials"}), 401

    user_id, full_name, stored_password, role, status = user

    if stored_password != password:
        return jsonify({"error": "Invalid Credentials"}), 401

    if status != "ACTIVE":
        return jsonify({"error": "User not approved"}), 403

    return jsonify({
        "message": "Login Success",
        "user_id": user_id,
        "full_name": full_name,
        "role": role
    }), 200


# -------------------------
# GET ALL USERS (By Status)
# -------------------------
@app.route('/api/list-users', methods=['GET'])
def get_users():
    cur = mysql.connection.cursor()
    try:
        cur.execute("""
            SELECT id, full_name, email, role, status, admin_id, nurse_id, anaesthetist_id, created_at
            FROM users
        """)
        rows = cur.fetchall()
        
        result = []
        for r in rows:
            result.append({
                "id": r[0],
                "full_name": r[1],
                "email": r[2],
                "role": r[3],
                "status": r[4],
                "admin_id": r[5],
                "nurse_id": r[6],
                "anaesthetist_id": r[7],
                "created_at": str(r[8]) if r[8] else "Unknown"
            })
        return jsonify(result), 200

    except Exception as e:
        return jsonify({"error": "Database error in get_users", "details": str(e)}), 500
    finally:
        cur.close()


# -------------------------
# ADMIN APPROVE USER
# -------------------------
@app.route('/api/users/<email>/approve', methods=['PUT'])
def approve_user(email):
    cur = mysql.connection.cursor()
    try:
        cur.execute("SELECT id FROM users WHERE email=%s", (email,))
        user = cur.fetchone()

        if not user:
            return jsonify({"error": "User not found"}), 404

        user_id = user[0]

        cur.execute("UPDATE users SET status='ACTIVE' WHERE email=%s", (email,))
        mysql.connection.commit()

    except Exception as e:
        mysql.connection.rollback()
        return jsonify({"error": "Database error", "details": str(e)}), 500

    finally:
        cur.close()

    add_audit_log(user_id, "User approved by admin")
    return jsonify({"message": "User Approved"}), 200


# -------------------------
# ADMIN REJECT USER
# -------------------------
@app.route('/api/users/<email>/reject', methods=['PUT'])
def reject_user(email):

    cur = mysql.connection.cursor()

    try:
        cur.execute("SELECT id FROM users WHERE email=%s", (email,))
        user = cur.fetchone()

        if not user:
            return jsonify({"error": "User not found"}), 404

        user_id = user[0]

        cur.execute("UPDATE users SET status='REJECTED' WHERE email=%s", (email,))
        mysql.connection.commit()

    except Exception as e:
        mysql.connection.rollback()
        return jsonify({"error": str(e)}), 500

    finally:
        cur.close()

    add_audit_log(user_id, "User rejected by admin")

    return jsonify({"message": "User Rejected"}), 200


# -------------------------
# CREATE TROLLEY
# -------------------------
@app.route('/api/trolleys/create', methods=['POST'])
def create_trolley():
    data = request.get_json() or {}
    name = data.get('name')
    location = data.get('location')
    trolley_type = data.get('type')
    created_by = data.get('created_by')

    if not all([name, location, trolley_type, created_by]):
        return jsonify({"error": "name, location, type, created_by are required"}), 400

    cur = mysql.connection.cursor()
    try:
        cur.execute("""
            INSERT INTO trolleys(name, location, type, created_by, status)
            VALUES(%s,%s,%s,%s,%s)
        """, (name, location, trolley_type, created_by, 'NOT_CHECKED'))
        mysql.connection.commit()
        trolley_id = cur.lastrowid
    except Exception as e:
        mysql.connection.rollback()
        return jsonify({"error": "Database error", "details": str(e)}), 500
    finally:
        cur.close()

    if created_by:
        add_audit_log(created_by, f"Trolley created (ID={trolley_id})")

    return jsonify({"message": "Trolley Created", "trolley_id": trolley_id}), 201


# GET ALL TROLLEYS
@app.route('/api/trolleys', methods=['GET'])
def get_trolleys():
    cur = mysql.connection.cursor()
    cur.execute("SELECT id, name, location, type, status, created_by, created_at FROM trolleys ORDER BY id DESC")
    rows = cur.fetchall()
    cur.close()

    result = []
    for r in rows:
        result.append({
            "id": r[0],
            "name": r[1],
            "location": r[2],
            "type": r[3],
            "status": r[4],
            "created_by": r[5],
            "created_at": str(r[6])
        })
    return jsonify(result), 200


# ============================================================
# CHECKLIST SESSIONS
# ============================================================

# START CHECKLIST (NURSE)
@app.route('/api/checklist/start', methods=['POST'])
def start_checklist():
    data = request.get_json() or {}
    trolley_id = data.get('trolley_id')
    nurse_id = data.get('nurse_id')

    if not trolley_id or not nurse_id:
        return jsonify({"error": "trolley_id and nurse_id required"}), 400

    cur = mysql.connection.cursor()
    try:
        cur.execute("SELECT status FROM trolleys WHERE id=%s", (trolley_id,))
        t = cur.fetchone()
        if not t:
            return jsonify({"error": "Trolley not found"}), 404

        # Check if there's already an IN_PROGRESS session for this trolley
        cur.execute("""
            SELECT id FROM checklist_sessions 
            WHERE trolley_id=%s AND status='IN_PROGRESS' 
            ORDER BY id DESC LIMIT 1
        """, (trolley_id,))
        existing_session = cur.fetchone()

        if existing_session:
            session_id = existing_session[0]
            # Optionally update the nurse_id if it's a different nurse resuming
            cur.execute("UPDATE checklist_sessions SET nurse_id=%s WHERE id=%s", (nurse_id, session_id))
            mysql.connection.commit()
            return jsonify({"message": "Resuming existing checklist", "session_id": session_id}), 200

        cur.execute("""
            INSERT INTO checklist_sessions(trolley_id, nurse_id, status)
            VALUES(%s,%s,'IN_PROGRESS')
        """, (trolley_id, nurse_id))
        session_id = cur.lastrowid

        cur.execute("UPDATE trolleys SET status='IN_CHECK' WHERE id=%s", (trolley_id,))
        mysql.connection.commit()
    except Exception as e:
        mysql.connection.rollback()
        return jsonify({"error": "Database error", "details": str(e)}), 500
    finally:
        cur.close()

    add_audit_log(nurse_id, f"Checklist started (Trolley={trolley_id}, Session={session_id})")
    return jsonify({"message": "Checklist Started", "session_id": session_id}), 201


# SUBMIT CHECKLIST (NURSE)
@app.route('/api/checklist/submit', methods=['PUT'])
def submit_checklist():
    data = request.get_json() or {}
    session_id = data.get('session_id')
    trolley_id = data.get('trolley_id')
    nurse_id = data.get('nurse_id')

    if not all([session_id, trolley_id, nurse_id]):
        return jsonify({"error": "session_id, trolley_id, nurse_id required"}), 400

    cur = mysql.connection.cursor()
    try:
        cur.execute("UPDATE checklist_sessions SET status='SUBMITTED', submitted_at=NOW() WHERE id=%s", (session_id,))
        
        # Calculate status based on items in this session
        cur.execute("SELECT condition_status FROM checklist_item_status WHERE session_id=%s", (session_id,))
        items = cur.fetchall()
        
        # After submission by nurse, trolley status becomes PENDING_VERIFICATION
        cur.execute("UPDATE trolleys SET status='PENDING_VERIFICATION' WHERE id=%s", (trolley_id,))
        mysql.connection.commit()
    except Exception as e:
        mysql.connection.rollback()
        return jsonify({"error": "Database error", "details": str(e)}), 500
    finally:
        cur.close()

    add_audit_log(nurse_id, f"Checklist submitted (Trolley={trolley_id}, Session={session_id})")
    return jsonify({"message": "Submitted for Verification"}), 200


# ============================================================
# CHECKLIST ITEM STATUS
# ============================================================

# ADD ITEM STATUS (NURSE)
@app.route('/api/checklist/item', methods=['POST'])
def add_item_status():
    data = request.get_json() or {}
    session_id = data.get('session_id')
    item_id = data.get('item_id')  # optional
    item_name = data.get('item_name')
    condition_status = data.get('condition_status')
    expiry_date = data.get('expiry_date')
    remarks = data.get('remarks')

    if not all([session_id, item_name, condition_status]):
        return jsonify({"error": "session_id, item_name, condition_status required"}), 400

    cur = mysql.connection.cursor()
    try:
        cur.execute("""
            INSERT INTO checklist_item_status(session_id, item_id, item_name, condition_status, expiry_date, remarks)
            VALUES(%s,%s,%s,%s,%s,%s)
        """, (session_id, item_id, item_name, condition_status, expiry_date, remarks))
        mysql.connection.commit()
    except Exception as e:
        mysql.connection.rollback()
        return jsonify({"error": "Database error", "details": str(e)}), 500
    finally:
        cur.close()

    return jsonify({"message": "Item Recorded"}), 201


# GET ALL ITEMS FOR A SESSION
@app.route('/api/checklist/session/<int:session_id>/items', methods=['GET'])
def get_session_items(session_id):
    cur = mysql.connection.cursor()
    cur.execute("""
        SELECT id, item_id, item_name, condition_status, expiry_date, remarks
        FROM checklist_item_status
        WHERE session_id=%s
        ORDER BY id ASC
    """, (session_id,))
    rows = cur.fetchall()
    cur.close()

    items = []
    for r in rows:
        items.append({
            "id": r[0],
            "item_id": r[1],
            "item_name": r[2],
            "condition_status": r[3],
            "expiry_date": str(r[4]) if r[4] else None,
            "remarks": r[5]
        })
    return jsonify(items), 200

# VERIFICATION (ANAESTHETIST)
@app.route('/api/verify', methods=['POST'])
def verify():
    data = request.get_json() or {}
    session_id = data.get('session_id')
    anaesthetist_id = data.get('anaesthetist_id')
    decision = data.get('decision')  # READY / NOT_READY
    remarks = data.get('remarks')

    if not all([session_id, anaesthetist_id, decision]):
        return jsonify({"error": "session_id, anaesthetist_id, decision required"}), 400

    cur = mysql.connection.cursor()
    try:
        cur.execute("SELECT trolley_id FROM checklist_sessions WHERE id=%s", (session_id,))
        s = cur.fetchone()
        if not s:
            return jsonify({"error": "Session not found"}), 404

        trolley_id = s[0]

        cur.execute("SELECT status FROM trolleys WHERE id=%s", (trolley_id,))
        t = cur.fetchone()
        if not t:
            return jsonify({"error": "Trolley not found"}), 404

        # Verification can happen for any active status after submission
        allowed_statuses = ["PENDING_VERIFICATION", "READY", "ATTENTION", "CRITICAL", "IN_CHECK"]
        if t[0] not in allowed_statuses:
            return jsonify({"error": f"Trolley status '{t[0]}' not valid for verification"}), 409

        # Check item conditions
        cur.execute("""
            SELECT condition_status 
            FROM checklist_item_status
            WHERE session_id=%s
        """, (session_id,))

        items = cur.fetchall()

        # Rule matches nurse submission: Any EXPIRED -> CRITICAL, Any MISSING -> ATTENTION, Else -> READY
        status = "READY"
        has_missing = False
        for (st,) in items:
            if st == "EXPIRED":
                status = "CRITICAL"
                break
            if st == "MISSING":
                has_missing = True
        
        if status == "READY" and has_missing:
            status = "ATTENTION"

        # Override with decision if needed
        if decision == "NOT_READY":
            status = "CRITICAL"

        cur.execute("""
            INSERT INTO verification(session_id, anaesthetist_id, decision, remarks)
            VALUES(%s,%s,%s,%s)
        """, (session_id, anaesthetist_id, decision, remarks))

        cur.execute("UPDATE trolleys SET status=%s WHERE id=%s", (status, trolley_id))

        cur.execute("UPDATE checklist_sessions SET status='VERIFIED' WHERE id=%s", (session_id,))
        mysql.connection.commit()

    except Exception as e:
        mysql.connection.rollback()
        return jsonify({"error": "Database error", "details": str(e)}), 500
    finally:
        cur.close()

    add_audit_log(anaesthetist_id, f"Verification done (Session={session_id}, Decision={decision})")
    return jsonify({"message": "Verified", "decision": decision}), 200

# EMERGENCY QUICK CHECK
@app.route('/api/emergency-check', methods=['POST'])
def emergency_check():
    data = request.get_json() or {}
    trolley_id = data.get('trolley_id')
    anaesthetist_id = data.get('anaesthetist_id')
    checks = data.get('checks')

    if not trolley_id or not anaesthetist_id or not isinstance(checks, list):
        return jsonify({"error": "trolley_id, anaesthetist_id, checks(list) required"}), 400

    cur = mysql.connection.cursor()
    try:
        cur.execute("SELECT status FROM trolleys WHERE id=%s", (trolley_id,))
        t = cur.fetchone()
        if not t:
            return jsonify({"error": "Trolley not found"}), 404

        if t[0] != "READY":
            return jsonify({"error": "Emergency check allowed only for READY trolleys"}), 409

        any_no = False
        for c in checks:
            item_name = c.get('item_name')
            response = c.get('response')
            if not item_name or not response:
                continue

            if response == "NO":
                any_no = True

            cur.execute("""
                INSERT INTO emergency_quick_checks(trolley_id, anaesthetist_id, item_name, response)
                VALUES(%s,%s,%s,%s)
            """, (trolley_id, anaesthetist_id, item_name, response))

        if any_no:
            cur.execute("UPDATE trolleys SET status='CRITICAL' WHERE id=%s", (trolley_id,))

        mysql.connection.commit()

    except Exception as e:
        mysql.connection.rollback()
        return jsonify({"error": "Database error", "details": str(e)}), 500
    finally:
        cur.close()

    add_audit_log(anaesthetist_id, f"Emergency check done (Trolley={trolley_id})")
    return jsonify({"message": "Emergency check saved", "trolley_status": "CRITICAL" if any_no else "READY"}), 200

# AUDIT LOGS
@app.route('/api/audit-logs', methods=['GET'])
def audit_logs():
    cur = mysql.connection.cursor()
    cur.execute("SELECT id, user_id, action_description, created_at FROM audit_logs ORDER BY id DESC LIMIT 200")
    rows = cur.fetchall()
    cur.close()

    logs = []
    for r in rows:
        logs.append({
            "id": r[0],
            "user_id": r[1],
            "action_description": r[2],
            "created_at": str(r[3])
        })
    return jsonify(logs), 200

# -------------------------
# HOME
# -------------------------
@app.route('/')
def home():
    return "Flask Server Working"

if __name__ == '__main__':
    app.run(host="0.0.0.0", port=5000, debug=True)
