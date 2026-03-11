# Anaesthesia Emergency Trolley Organization System - Architecture & Flow

## 1. User Roles & Responsibilities

### **Anaesthetist (Doctor)**
*   **Primary Goal:** Validation & Safety Assurance.
*   **Key Actions:**
    *   Review submitted checklists from Nurses.
    *   Approve/Reject trolley status.
    *   View alerts for expired/missing items.
    *   Access historical audit logs.
*   **Dashboard Needs:**
    *   **Alerts Panel:** High-priority warnings (e.g., "Trolley 3: Adrenaline Expired").
    *   **Pending Reviews:** List of checklists waiting for doctor approval.
    *   **Quick Access:** Search/Filter functionality for specific drugs/equipment.

### **OT Nurse**
*   **Primary Goal:** Execution & Maintenance.
*   **Key Actions:**
    *   Perform daily physical inspections.
    *   Mark items as Present/Missing/Expired.
    *   Report damaged equipment.
    *   Submit checklists for review.
*   **Dashboard Needs:**
    *   **Daily Task:** "Start Morning Inspection" prominent button.
    *   **Status Overview:** "Trolley 1: Checked", "Trolley 2: Pending".
    *   **Quick Report:** Faulty equipment reporting tool.

### **Administrator**
*   **Primary Goal:** Governance & System Management.
*   **Key Actions:**
    *   Manage User Accounts (Add/Remove Staff).
    *   Configure Checklist Templates (Add new drugs/tools).
    *   Monitor Compliance (Completion rates).
*   **Dashboard Needs:**
    *   **Analytics:** Compliance Disks/Graphs.
    *   **Management Grid:** Buttons for "Users", "Trolleys", "Reports".

## 2. Application Flow

### **Authentication Phase**
1.  **Splash Screen**
2.  **Intro/Onboarding**
3.  **Role Selection Screen** (`SelectRoleActivity`)
    *   User selects Role -> Passes `ROLE` data to Login.
4.  **Login Screen** (`LoginActivity`)
    *   User authenticates -> System checks Role + Credentials.
    *   Success -> Redirects to specific Role Dashboard.

### **Operational Phase (Post-Login)**

#### **Flow A: The Nurse (Inspection)**
1.  **Nurse Dashboard**: Sees "Daily Inspection Pending".
2.  **Tab/Click**: "Start Inspection".
3.  **Select Trolley**: Chooses specific trolley (e.g., "Trolley #1 - OT 1").
4.  **Checklist Screen**: Iterates through drawers (A-E).
    *   Drawer 1: Top Surface (Defibrillator check).
    *   Drawer 2: Airway & Breathing.
    *   ...etc.
5.  **Submission**: Clicks "Submit for Verification". Status changes to `PENDING_LOVAL`.

#### **Flow B: The Anaesthetist (Validation)**
1.  **Anesth Dashboard**: Sees notification "Trolley #1 Pending Verification".
2.  **Click**: Opens Trolley #1 Summary.
3.  **Review**: Checks reported issues (if any).
4.  **Action**: Clicks "Approve" or "Reject".
    *   **Approve**: Status becomes `READY`.
    *   **Reject**: Status becomes `FLAGGED`, Nurse notified to fix.

#### **Flow C: The Admin (Management)**
1.  **Admin Dashboard**: Views "Compliance: 85%".
2.  **Click**: "Manage Users".
3.  **Action**: Adds new Nurse account.
4.  **Click**: "Reports".
5.  **View**: Monthly trolley audit logs.

## 3. Screen Maps & Connections

*   **Common Screens** (Reused with Role logic):
    *   `SelectTrolleyActivity`: Filtered by permission (Nurse sees all, Doc sees issues/pending).
    *   `ChecklistActivity`:
        *   Nurse Mode: Editable checkboxes.
        *   Doc Mode: Read-only / Approval buttons.
    *   `ChecklistHistoryActivity`: Historical logs.

*   **Role-Specific Screens**:
    *   `AnaesthetistDashboardActivity`: Focus on Alerts & Approvals.
    *   `NurseDashboardActivity`: Focus on Tasks & Entry.
    *   `AdminDashboardActivity`: Focus on Metrics & Configuration.
