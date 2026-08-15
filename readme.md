# AI-Academic Evaluation Platform

A robust, asynchronous system for managing academic assignments, automated grading via LLMs, and performance tracking.

## Overview

This platform allows teachers to create assignments with custom grading rubrics, students to submit work, and an AI-driven pipeline to provide automated feedback and scoring.

## Core Features

* **AI-Driven Grading:** Multi-tier LLM failover system (Primary -> Secondary -> Tertiary) to ensure reliability.
* **Real-time Feedback:** Uses WebSockets to push status updates from the server to the student's browser.
* **Teacher Controls:** Customizable model selection per assignment and manual grade override capabilities.
* **Audit-Ready:** Maintains full history of both AI-generated grades and teacher manual overrides.
* **Security & Access:** Attribute-Based Access Control (ABAC) to ensure granular permission management.

## System Architecture

## Data Schema Highlights

* **Assignments:** Configurable rubrics and model selection.
* **Submissions:** Tracks lifecycle from `PENDING` to `GRADED` or `MANUAL_REVIEW_REQUIRED`.
* **Grades:** Distinct fields for AI-generated scores and manual teacher overrides.
* **UsageLogs:** Tracks token consumption for monthly billing per teacher.

## Security & Reliability

* **Authentication:** Integrated via third-party providers (e.g., Clerk/Auth0) to ensure secure identity management.
* **Failover Protocol:** If an LLM fails to output valid JSON, the system automatically tries the next configured model in the pipeline before flagging for manual review.
* **Separation of Concerns:** Grading logic, authentication, and route handling are strictly decoupled to maintain code maintainability.

## Worksheet Upload Flow

* The Kotlin app uploads worksheet images directly to a Supabase Storage bucket.
* The backend stores the returned storage metadata on `Submission.worksheet_assets` and keeps the relational submission/grade records in Postgres.
* A submission can be created with typed answers, uploaded worksheet assets, or both.
* If the mobile app has already run its on-device LLM, it can include the evaluation payload in the same request and the backend will persist the resulting `Grade` row.
* If no evaluation is included, the backend stores the submission as `PENDING` and leaves grading for a later step.

## StudentSide Local Setup

### What is already done

* Android app scaffolded in Kotlin + Jetpack Compose.
* Camera/gallery worksheet capture screen is present.
* Android app can call backend APIs for auth, assignments, uploads, and submissions.
* Backend already uses Prisma with a PostgreSQL schema for users, assignments, questions, submissions, answers, and grades.
* Backend already includes Supabase Storage signed-upload support.
* Submission records already support storing worksheet asset metadata and local-model evaluation payloads.

### What you still need in Supabase

* Create a Storage bucket named `worksheet_scans`, or change `SUPABASE_STORAGE_BUCKET` to match your preferred bucket name.
* Copy your Supabase Postgres connection string into `DATABASE_URL`.
* Copy your Supabase project URL into `SUPABASE_URL`.
* Copy your Supabase service role key into `SUPABASE_SERVICE_ROLE_KEY`.
* Keep the service role key only on the server side. Do not place it in the Android app.

### Server setup

1. Copy `server/.env.example` to `server/.env`.
2. Fill in the Supabase values from your existing project.
3. Run `npm install` inside `server/` if dependencies are not installed yet.
4. Run `npm run db:generate`.
5. Run `npm run db:push` or `npm run db:migrate`.
6. Run `npm run dev`.

The API will start on `http://localhost:3000/api`.

### Android setup

* The emulator base URL is already configured as `http://10.0.2.2:3000/api/` in `android/app/build.gradle.kts`.
* `10.0.2.2` works for the Android emulator only.
* If you use a physical Android device, replace that URL with your computer's LAN IP and ensure the phone and laptop are on the same network.
* Cleartext HTTP to `10.0.2.2` and `localhost` is already allowed in `network_security_config.xml`.

### Running from VS Code

* You can continue backend development in VS Code right now.
* You can edit the Android code in VS Code, but building/running the app is easiest through Android Studio because this repo is missing the `gradlew` shell script.
* If you want full VS Code Android builds on Linux/macOS, restore the Gradle wrapper script with `gradle wrapper` or regenerate it from Android Studio.

## Technology Stack

* **Backend:** Node.js / Express
* **Database:** PostgreSQL
* **Real-time:** Socket.io
* **Auth:** Clerk / Auth0
* **Infrastructure:** Docker (for future sandbox execution)
