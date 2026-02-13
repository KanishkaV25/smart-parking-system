# Git Push Guide - Smart Parking System

## 📋 Files That Should NOT Be Pushed

The `.gitignore` file is already configured, but here's what gets excluded:

### ❌ DO NOT PUSH:

1. **Build artifacts:**
   - `target/` folder (compiled classes, JAR files)
   - `*.jar`, `*.war`, `*.ear` files
   - `*.class` files

2. **IDE files:**
   - `.idea/` (IntelliJ IDEA)
   - `*.iml` files
   - `.vscode/` (VS Code)
   - `.classpath`, `.project` (Eclipse)

3. **OS files:**
   - `.DS_Store` (macOS)
   - `Thumbs.db` (Windows)
   - `Desktop.ini`

4. **Logs:**
   - `*.log` files
   - `logs/` folder

5. **Temporary files:**
   - `*.tmp`, `*.bak`, `*.swp`, `*~`

### ✅ SAFE TO PUSH:

- ✅ All source code (`src/`)
- ✅ `pom.xml`
- ✅ `README.md`, `DEPLOYMENT.md`, `CONCURRENCY.md`
- ✅ `.gitignore`
- ✅ `render.yaml` (deployment config)
- ✅ `build_and_run.bat`, `run_app.bat` (build scripts)
- ✅ `application.yml` (development config - OK for demo)
- ✅ `application-production.yml` (uses env vars - safe)

---

## 🚀 Git Bash Commands

### Step 1: Navigate to Project Directory

```bash
cd /g/smart-parking-system
```

**OR** if Git Bash uses Windows-style paths:

```bash
cd g:/smart-parking-system
```

### Step 2: Check Git Status

```bash
git status
```

This shows what files are changed/untracked.

### Step 3: Initialize Git (if not already done)

```bash
git init
```

### Step 4: Add GitHub Remote

**First, create a repository on GitHub:**
1. Go to https://github.com
2. Click **"New repository"**
3. Name it: `smart-parking-system`
4. **DO NOT** check "Initialize with README"
5. Click **"Create repository"**
6. Copy the repository URL (e.g., `https://github.com/YOUR_USERNAME/smart-parking-system.git`)

**Then add remote:**

```bash
git remote add origin https://github.com/YOUR_USERNAME/smart-parking-system.git
```

**OR if you prefer SSH:**

```bash
git remote add origin git@github.com:YOUR_USERNAME/smart-parking-system.git
```

**To check if remote is set:**

```bash
git remote -v
```

### Step 5: Stage All Files

```bash
git add .
```

**To see what will be committed:**

```bash
git status
```

**To see detailed changes:**

```bash
git diff --cached
```

### Step 6: Commit Changes

```bash
git commit -m "Smart Parking System - Production Ready

- Layered architecture (Controller → Service → Repository)
- JWT authentication with BCrypt
- DTO layer with validation
- Global exception handling
- Database indexes for performance
- Real-time dashboard with charts
- Signup feature implemented
- Deployment ready (Render.com)"
```

**OR shorter:**

```bash
git commit -m "Smart Parking System - Production Ready"
```

### Step 7: Push to GitHub

```bash
git branch -M main
git push -u origin main
```

**If you get authentication error:**

- **HTTPS:** GitHub will prompt for username and Personal Access Token (not password)
- **SSH:** Make sure your SSH key is added to GitHub

**If remote branch already exists:**

```bash
git push -u origin main --force
```

⚠️ **Warning:** `--force` overwrites remote. Only use if you're sure!

---

## 🔍 Verify Before Pushing

### Check what will be pushed:

```bash
# See all files that will be committed
git ls-files

# Check if sensitive files are excluded
git check-ignore -v target/
git check-ignore -v *.jar
```

### Review changes:

```bash
# See all changes
git diff

# See staged changes
git diff --cached

# See file list
git status
```

---

## 📝 Complete Command Sequence

**Copy-paste this entire block:**

```bash
# Navigate to project
cd /g/smart-parking-system

# Check status
git status

# Initialize (if needed)
git init

# Add remote (replace YOUR_USERNAME)
git remote add origin https://github.com/YOUR_USERNAME/smart-parking-system.git

# Stage all files
git add .

# Verify what will be committed
git status

# Commit
git commit -m "Smart Parking System - Production Ready"

# Push
git branch -M main
git push -u origin main
```

---

## 🐛 Troubleshooting

### "fatal: not a git repository"

```bash
git init
```

### "remote origin already exists"

```bash
# Remove old remote
git remote remove origin

# Add new remote
git remote add origin https://github.com/YOUR_USERNAME/smart-parking-system.git
```

### "Updates were rejected"

```bash
# Pull first (if remote has commits)
git pull origin main --allow-unrelated-histories

# Then push
git push -u origin main
```

### "Authentication failed"

- **HTTPS:** Use Personal Access Token instead of password
- **SSH:** Check `ssh -T git@github.com` to verify SSH key

---

## ✅ After Pushing

1. **Verify on GitHub:**
   - Go to your repository
   - Check all files are there
   - Verify `target/` folder is NOT visible

2. **Update README:**
   - Add GitHub repo link to README
   - Add deployment link if deployed

3. **Set up deployment:**
   - Follow `DEPLOYMENT.md` to deploy on Render.com

---

**That's it! Your code is now on GitHub! 🎉**
