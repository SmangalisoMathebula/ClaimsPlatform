 Claims Platform

A web application for managing insurance claims. Customers log in, view their policies and file claims. An admin assigns each new claim to an assessor, and the assessor approves it (with an approved amount) or rejects it (with a reason). Every status change is saved in a claim history table.

Built with Java 8, Servlets, JSP/JSTL, MySQL, Apache Tomcat 9 and Maven.

 -Screenshots

 Customer dashboard
<img width="1221" height="792" alt="Screenshot 2026-12-07 123833" src="https://github.com/user-attachments/assets/5b5ef470-6499-4716-9edc-83d10a7693ac" />

 Admin queue
<img width="1327" height="411" alt="Screenshot 2026-12-07 123924" src="https://github.com/user-attachments/assets/c6bcc052-93e6-4fcc-b87d-6a7939ca61f2" />

 Assessor decision
 <img width="1507" height="665" alt="Screenshot 2026-12-07 124036" src="https://github.com/user-attachments/assets/eb015596-8f2d-419d-836b-1f86fc05038e" />

 Features

- Registration and login with three roles: Customer, Admin and Assessor
- Customers see their policies and claims, and file new claims against active policies
- Admins see new claims waiting for review and assign each one to an assessor
- Assessors see the claims assigned to them and approve (with an approved amount) or reject (with a reason)
- A full audit trail: every status change is recorded with who made it, when, and a note

 Claim Workflow


Customer files claim        Admin assigns claim        Assessor decides
     SUBMITTED        ->       UNDER_REVIEW        ->   APPROVED or REJECTED


The `PAID` status exists in the database for a future payment step.

 Business Rules

All rules are enforced on the server, not only in the browser.

Filing a claim
- The policy must belong to the logged-in customer and be `ACTIVE`
- The incident date must be inside the policy period and not in the future
- The amount must be greater than zero and not more than the policy's cover amount
- The description must be at least 10 characters

Assigning a claim
- Only an admin can assign claims, and only to a user with the assessor role
- A claim can only be assigned once

Deciding a claim
- An assessor can only decide claims assigned to them that are still under review
- The approved amount must be greater than zero and cannot exceed the amount claimed
- A rejection requires a reason of at least 5 characters

Data integrity
- Creating a claim, assigning a claim and recording a decision each save the claim change and its history entry in a single database transaction, so one can never be saved without the other

 Security

- Passwords are hashed with BCrypt and never stored in plain text
- All database access uses prepared statements, which protects against SQL injection
- A new session is created at login to protect against session fixation, and sessions expire after 30 minutes of inactivity
- Every protected servlet checks the logged-in user's role on the server
- Output on the pages is escaped with `c:out`
- Public registration always creates a customer account, so users cannot choose their own role

 Tech Stack

 Area | Technology 
 Language | Java 8 |
 Web | Servlets 4, JSP, JSTL 
 Database | MySQL 8 with JDBC 
 Server | Apache Tomcat 9 
 Build | Maven 
 Password hashing | jBCrypt 

 Project Structure


src/main/java/com/smangaliso/claims/
    dao/       database access: UserDAO, PolicyDAO, ClaimDAO, AssessorClaimDAO
    model/     data classes: User, Policy, Claim
    service/   business rules: ClaimService
    servlet/   request handlers: register, login, logout, dashboard,
               submit claim, admin claims, assessor claims
    util/      DBUtil (database connection)
src/main/webapp/
    login.jsp, register.jsp, dashboard.jsp, claim-form.jsp,
    admin-claims.jsp, assessor-claims.jsp
db/
    schema.sql
pom.xml

 Pages

 URL | Who can use it | Purpose |
 `/register` | Anyone | Create a customer account |
 `/login` | Anyone | Log in |
 `/dashboard` | Logged-in users | Policies and claims (customers), links to work queues (admin, assessor) |
 `/claims/new` | Customers | File a new claim |
 `/admin/claims` | Admins | Assign new claims to assessors |
 `/assessor/claims` | Assessors | Approve or reject assigned claims |

 Getting Started

 Requirements

- JDK 8 or newer
- Apache Tomcat 9
- MySQL 8
- An IDE that can run a Maven web application on Tomcat 9 (the project was built in NetBeans)

 1. Get the code

Clone the repository, or download it as a ZIP from GitHub and unzip it:

```
git clone https://github.com/SmangalisoMathebula/ClaimsPlatform.git
```

 2. Create the database

Open MySQL and run the script in `db/schema.sql`. It creates a database called `claimsdb` with all the tables.

 3. Set your database connection

Open `src/main/java/com/smangaliso/claims/util/DBUtil.java` and set `URL`, `USER` and `PASSWORD` to match your MySQL setup.

Do not commit your real password. For anything beyond local development, load these values from environment variables or a settings file kept outside the repository.

 4. Build and run

Open the project in your IDE, run **Clean and Build**, then run it on Tomcat 9.

Open `http://localhost:8080/ClaimsPlatform/login` (use your own Tomcat port if it is different).

 5. Create the first users and policies

Register through the registration page. Everyone starts as a customer. Then promote one account to admin and another to assessor in MySQL:

sql
USE claimsdb;
UPDATE users SET role = 'ADMIN' WHERE email = 'your-admin@example.com';
UPDATE users SET role = 'ASSESSOR' WHERE email = 'your-assessor@example.com';


Add some policies for a customer using the example `INSERT` at the bottom of `db/schema.sql`. Then log in as the customer and file a claim, log in as the admin to assign it, and log in as the assessor to decide it.

 Known Limitations

- Policies and staff accounts are created with SQL, as there is no admin screen for them yet
- No CSRF tokens on forms
- No automated tests yet
- The payment step (`PAID` status) is not built

 Possible Improvements

- Claim detail page for customers showing the assessor's decision and the full history
- Admin screens for managing policies and users
- Unit tests for the business rules in `ClaimService`
- CSRF protection and login attempt limits
- Environment-based configuration for database settings

 What I Learned

<!-- Rewrite this section in your own words. Employers read it. -->

- Structuring a web application in layers (servlet, service, data access, model)
- Enforcing business rules on the server instead of trusting the browser
- Using database transactions so related records are saved together
- Handling authentication, sessions and role-based access safely
- Keeping credentials out of source control

 Author

Smangaliso Mathebula
GitHub: [@SmangalisoMathebula](https://github.com/SmangalisoMathebula)
