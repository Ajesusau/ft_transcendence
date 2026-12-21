# Branching and Version Control Guidelines

To keep our monorepo organized and ensure that backend, frontend, and infrastructure code integrate without conflicts, we follow a structured workflow.

## 1. The Golden Rule

> **Nobody codes directly on `main` or `develop`.**
> All new code is developed on temporary branches created exclusively from `develop` and deleted after being merged back into `develop`.

## 2. Main Branches (Permanent)

* **`main`**: The production branch. It only contains 100% stable, deployment-ready code.
* **`develop`**: Our primary integration environment. It holds work-in-progress versions and lets the whole team verify that the complete system stays accessible and stable.

## 3. Working Branches (Temporary)

When creating a new branch from `develop`, it is mandatory to use one of the following prefixes to indicate the purpose of the work:

* **`feature/*` (New Features):** Used for complex developments (e.g., `feature/user-system`). On this single branch, modify the Java, TypeScript, and whatever else is needed to guarantee all parts remain compatible before merging back into the shared environment.
* **`fix/*` (Bug Fixes):** Used to resolve detected bugs. To avoid creating a branch for every typo or minor visual issue, you can group several fixes into one branch (e.g., `fix/minor-ui-fixes`) and merge the batch together.
* **`chore/*` (Maintenance):** Used for routine tasks that are neither new features nor bug fixes, such as code refactoring or dependency updates (e.g., `chore/refactor-backend`).
* **`config/*` (Infrastructure):** Dedicated to modifying base files such as `docker-compose.yml`, Nginx configurations, or environment variables (e.g., `config/nginx-routes`). Because these changes can break local environments for the rest of the team, it is vital to test them in isolation before pushing them to `develop`.

### 3.1. Branch Naming Rules

To avoid Git syntax errors and keep the project history easy to read, all branch names must follow these two rules:

* **No spaces allowed:** Always use hyphens (`-`) to separate words (*kebab-case*).
* **Extreme conciseness (2 to 3 words):** The name must be a very direct summary of the task, not a full sentence.

**Good examples:**
* `feature/google-login`
* `fix/menu-ui`
* `config/nginx-routes`

**Bad examples:**
* `feature/login with google` *(Contains spaces)*
* `fix/fix-the-color-of-the-main-button` *(Too long)*

## 4. Commit Structure

To keep the commit history clean, traceable, and easy to read, all commit messages must follow a standardized structure:

> `type(scope): brief description of the change`
>
> `[optional body]`

* **type:** Indicates the intent of the committed code. It should directly match the type of branch you are working on (see the list in the next section).
* **scope (optional):** Indicates which part of the monorepo was modified. For our project, using `(back)`, `(front)`, or `(devops)` is recommended.
* **description:** A clear, direct message written in the imperative mood (e.g., "add", "fix"). Do not end with a period.
* **body (optional):** Separated from the description by a blank line. Ideal for breaking down complex tasks or providing additional context about the change.

## 5. Allowed Commit Types

According to our guidelines, we strictly use the following tags:

* **`feat`**: New features or functionality.
* **`fix`**: Bug fixes.
* **`docs`**: Documentation changes (e.g., README).
* **`style`**: Formatting, spacing, commas, etc. (does not affect code logic).
* **`refactor`**: Code refactoring (structural changes that neither add features nor fix bugs).
* **`test`**: Adding or modifying tests.

## 6. Best Practice Examples

**Example 1: Simple commits (without body)**

```text
* feat(back): add user registration endpoint
* fix(front): fix main login button color
* chore(back): remove obsolete commented-out code
* config(infra): adjust exposed ports in docker-compose
* docs: update installation instructions in readme
```

**Example 2: Detailed commit (with optional body)**

```text
feat(back): add user authentication flow

	- Implement login controller
	- Create JWT token validations
	- Add access audit logging
```
