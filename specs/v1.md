### Finalized System Blueprint: AI-Powered Academic Evaluation Platform

This document serves as the ground-truth architecture for the development phase.

---

#### 1. Data Schema

* **Users:** `id`, `name`, `email`, `role`
* **Assignments:** `id`, `teacher_id`, `title`, `description`, `rubric`, `due_date`, `selected_model` (for billing/tiering)
* **Submissions:** `id`, `student_id`, `assignment_id`, `content`, `status` (PENDING, PROCESSING, GRADED, FAILED, MANUAL_REVIEW_REQUIRED), `created_at`
* **Grades:** `id`, `submission_id`, `ai_score`, `ai_feedback`, `teacher_score`, `teacher_comment`, `is_overridden`
* **UsageLogs:** `id`, `teacher_id`, `assignment_id`, `tokens_used`, `model_name`, `date`

#### 2. Architectural Logic & Security

* **Authorization (ABAC):** Use **Permissions** instead of Roles. Define actions (e.g., `ASSIGNMENT_CREATE`, `SUBMISSION_VIEW_OWN`) and assign them to roles.
* **Reliability Protocol:** * **Attempt Logic:** Primary -> Secondary -> Tertiary LLM.
* **Failover:** If all 3 fail, set status to `MANUAL_REVIEW_REQUIRED`.


* **State Management:** Use **WebSockets (Socket.io)** for real-time "interrupts" from server to client upon grading completion. Fall back to polling if the connection is lost.
* **Billing:** Track token consumption per `teacher_id` in `UsageLogs` to calculate monthly costs based on the chosen model tier.

#### 3. Data Flow

1. **Submission:** Student submits content via POST.
2. **Queueing:** Server acknowledges and assigns `PENDING` status.
3. **Processing:** Background worker fetches the submission, executes the 3-tier LLM protocol, and calculates token usage.
4. **Completion:** Server sends a WebSocket "interrupt" to the client; database marks record as `GRADED`.
5. **Audit:** Teacher/Admin reviews results, handles overrides, or escalates `MANUAL_REVIEW_REQUIRED` items.

#### 4. Development Constraints

* **Separation of Concerns:** Keep the `GraderService` (LLM interaction) and `AuthService` (Permission checks) strictly separated from your Express route handlers.
* **Consistency:** Treat human overrides as distinct `teacher_*` fields; never destroy the original AI response data.
* **Maintainability:** Use an external provider (Clerk/Auth0) to eliminate custom auth overhead.

---


