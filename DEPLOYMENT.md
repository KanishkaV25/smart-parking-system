# Deployment Guide

## Quick Deploy to Render.com

### Step 1: Prepare Your Code

1. Ensure all changes are committed:
   ```bash
   git add .
   git commit -m "Production ready"
   git push origin main
   ```

### Step 2: Set Up Database

Choose one of these options:

#### Option A: Railway (Recommended - Free Tier)

1. Go to [railway.app](https://railway.app)
2. Create new project → Add MySQL
3. Copy connection details:
   - Host: `containers-us-west-xxx.railway.app`
   - Port: `3306`
   - Database: `railway`
   - Username: `root`
   - Password: (shown in Railway dashboard)

#### Option B: Neon (Serverless Postgres)

1. Go to [neon.tech](https://neon.tech)
2. Create new project
3. Copy connection string

#### Option C: PlanetScale (MySQL Compatible)

1. Go to [planetscale.com](https://planetscale.com)
2. Create database
3. Copy connection string

### Step 3: Deploy to Render

1. **Sign Up**: Go to [render.com](https://render.com) and sign up with GitHub

2. **Create New Web Service**:
   - Click "New" → "Web Service"
   - Connect your GitHub repository
   - Select the repository

3. **Configure Service**:
   - **Name**: `smart-parking-system`
   - **Environment**: `Java`
   - **Build Command**: `mvn clean install -DskipTests`
   - **Start Command**: `java -jar target/parking-0.0.1-SNAPSHOT.jar`
   - **Instance Type**: Free tier (or paid for better performance)

4. **Add Environment Variables**:
   ```
   SPRING_PROFILES_ACTIVE=production
   SPRING_DATASOURCE_URL=jdbc:mysql://your-db-host:3306/your-db-name
   SPRING_DATASOURCE_USERNAME=your-username
   SPRING_DATASOURCE_PASSWORD=your-password
   SPRING_JPA_HIBERNATE_DDL_AUTO=update
   APPLICATION_SECURITY_JWT_SECRET_KEY=your-secret-key-min-256-bits
   APPLICATION_SECURITY_JWT_EXPIRATION=86400000
   SERVER_PORT=8080
   ```

   **Generate JWT Secret Key:**
   ```bash
   # On Linux/Mac
   openssl rand -hex 32
   
   # Or use online generator
   # https://www.allkeysgenerator.com/Random/Security-Encryption-Key-Generator.aspx
   ```

5. **Deploy**: Click "Create Web Service"

6. **Wait for Deployment**: Usually takes 5-10 minutes

7. **Access Your API**: `https://your-app-name.onrender.com`

### Step 4: Test Deployment

1. **Health Check**:
   ```
   GET https://your-app-name.onrender.com/actuator/health
   ```

2. **Login**:
   ```bash
   curl -X POST https://your-app-name.onrender.com/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username":"admin","password":"admin123"}'
   ```

3. **Test Parking**:
   ```bash
   curl -X POST https://your-app-name.onrender.com/park/entry \
     -H "Content-Type: application/json" \
     -H "Authorization: Bearer YOUR_JWT_TOKEN" \
     -d '{"licensePlate":"ABC-1234","vehicleType":"CAR"}'
   ```

## Alternative: Deploy with Docker

### Create Dockerfile

```dockerfile
FROM openjdk:17-jdk-slim

WORKDIR /app

COPY target/parking-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Build and Run

```bash
# Build
mvn clean package

# Build Docker image
docker build -t smart-parking .

# Run
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host:3306/db \
  -e SPRING_DATASOURCE_USERNAME=user \
  -e SPRING_DATASOURCE_PASSWORD=pass \
  smart-parking
```

## Environment Variables Reference

| Variable | Description | Example |
|----------|-------------|---------|
| `SPRING_DATASOURCE_URL` | Database connection URL | `jdbc:mysql://host:3306/db` |
| `SPRING_DATASOURCE_USERNAME` | Database username | `root` |
| `SPRING_DATASOURCE_PASSWORD` | Database password | `password123` |
| `APPLICATION_SECURITY_JWT_SECRET_KEY` | JWT signing key (min 256 bits) | `your-secret-key` |
| `APPLICATION_SECURITY_JWT_EXPIRATION` | JWT expiration in ms | `86400000` |
| `SERVER_PORT` | Server port | `8080` |

## Troubleshooting

### Build Fails

- Check Java version (must be 17+)
- Ensure Maven dependencies are correct
- Check build logs in Render dashboard

### Database Connection Fails

- Verify database is accessible from Render
- Check firewall rules
- Ensure connection string is correct
- Test connection from local machine first

### Application Crashes

- Check logs in Render dashboard
- Verify all environment variables are set
- Ensure database schema is created (ddl-auto=update)

## Post-Deployment Checklist

- [ ] Health endpoint responds: `/actuator/health`
- [ ] Login endpoint works: `/auth/login`
- [ ] JWT token is generated correctly
- [ ] Parking endpoints require authentication
- [ ] Database tables are created
- [ ] Swagger UI accessible: `/swagger-ui.html`

## Demo Video Tips

1. **Record 2-minute demo** showing:
   - Login → Get JWT token
   - Park vehicle → Get ticket
   - Exit vehicle → Calculate fee
   - View dashboard → See statistics

2. **Tools**:
   - OBS Studio (free)
   - Loom (easy sharing)
   - ScreenRec (simple)

3. **Add to README**:
   ```markdown
   ## 🎥 Demo Video
   [Watch Demo](https://your-video-link.com)
   ```

