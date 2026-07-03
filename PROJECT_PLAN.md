# Project Plan: Secure Grant Management Portal

This document outlines the epics, user stories, and acceptance criteria for the Grant Management Portal.

---

## Epic: User Authentication

### User Story 1: Local Registration and Login
**As a** prospective portal user (Grantor or Grantee),  
**I want to** register with my email and password and log in,  
**so that** I can access the system securely and get my access token.

#### Acceptance Criteria:
- **AC 1**: A POST request to `/api/auth/register` with `name`, `email`, and `password` creates a new user in the database. The password must be stored as a secure bcrypt hash, and the response must exclude the password or password hash.
- **AC 2**: A POST request to `/api/auth/login` with valid credentials returns a 200 OK status code along with a JSON response containing an `accessToken` (JWT).
- **AC 3**: The generated JWT contains `userId` and an array of `roles` in its claims, and has a defined expiration time.

### User Story 2: OAuth 2.0 Integration
**As a** user,  
**I want to** sign in using a Google account,  
**so that** I can authenticate quickly without creating another password.

#### Acceptance Criteria:
- **AC 1**: The `/api/auth/google/callback` endpoint receives an authorization code and exchanges it with the provider to retrieve the user's details.
- **AC 2**: If the Google user is logging in for the first time, a new user account is automatically created in the database and assigned the default `GRANTEE` role.
- **AC 3**: The callback endpoint returns a valid `accessToken` (JWT) for the authenticated user upon success.

---

## Epic: User Administration

### User Story 3: Assigning Roles (Admin Only)
**As an** Admin,  
**I want to** assign roles (like `GRANTOR` or `GRANTEE`) to users,  
**so that** I can delegate proper access permissions across the platform.

#### Acceptance Criteria:
- **AC 1**: A POST request to `/api/users/{userId}/roles` allows an authenticated `ADMIN` user to add a new role (e.g. `GRANTOR`) to the specified user.
- **AC 2**: Non-admin users or unauthenticated requests attempting to access this endpoint receive a 403 Forbidden or 401 Unauthorized response, respectively.

---

## Epic: Grant and Application Management

### User Story 4: Grant Creation and Management (Grantor Only)
**As a** Grantor,  
**I want to** create, update, and delete funding opportunities,  
**so that** applicants can see them and apply for funding.

#### Acceptance Criteria:
- **AC 1**: A POST request to `/api/grants` creates a new grant. The grant is automatically associated with the logged-in grantor user as its owner. Non-grantor roles receive a 403 Forbidden.
- **AC 2**: A PUT request to `/api/grants/{grantId}` allows updating the grant only if the logged-in user is the grantor who created it. Attempts by other grantors must return a 403 or 404 response.
- **AC 3**: A DELETE request to `/api/grants/{grantId}` allows the creator or any `ADMIN` user to remove the grant.

---

### User Story 5: Application Submission (Grantee Only)
**As a** Grantee,  
**I want to** view available grants and submit applications,  
**so that** I can request funding for my proposal.

#### Acceptance Criteria:
- **AC 1**: A GET request to `/api/grants` returns all active grants to any authenticated user.
- **AC 2**: A POST request to `/api/grants/{grantId}/apply` allows a user with the `GRANTEE` role to submit an application with a proposal.
- **AC 3**: A GET request to `/api/grants/{grantId}/applications` allows only the owning grantor to see all applications submitted for that grant.
