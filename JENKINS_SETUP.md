# Jenkins CI/CD Pipeline Setup Guide

This guide explains how to set up and configure the Jenkins CI/CD pipeline for the E-commerce Microservices Platform.

## Prerequisites

- Jenkins 2.300 or higher
- Jenkins plugins:
  - Pipeline
  - Docker Pipeline
  - AWS Steps
  - Git
  - JUnit
  - Credentials Binding
  - Blue Ocean (optional, for better UI)
- Docker installed on Jenkins agents
- Maven 3.8+ installed on Jenkins agents
- AWS CLI configured on Jenkins agents
- Access to Docker registry (Docker Hub, AWS ECR, etc.)

## Jenkins Configuration

### 1. Install Required Plugins

Navigate to **Manage Jenkins** → **Manage Plugins** → **Available** and install:

```
- Pipeline
- Docker Pipeline
- AWS Steps Plugin
- Git Plugin
- JUnit Plugin
- Credentials Binding Plugin
- Blue Ocean (optional)
- Slack Notification Plugin (optional)
```

### 2. Configure Credentials

Navigate to **Manage Jenkins** → **Manage Credentials** → **Global** → **Add Credentials**

#### Docker Registry Credentials

1. **Kind**: Username with password
2. **ID**: `docker-registry-credentials`
3. **Username**: Your Docker registry username
4. **Password**: Your Docker registry password/token
5. **Description**: Docker Registry Credentials

#### Docker Registry URL

1. **Kind**: Secret text
2. **ID**: `docker-registry-url`
3. **Secret**: Your Docker registry URL (e.g., `docker.io/yourorg` or `123456789.dkr.ecr.us-east-1.amazonaws.com`)
4. **Description**: Docker Registry URL

#### AWS Credentials

1. **Kind**: AWS Credentials
2. **ID**: `aws-credentials`
3. **Access Key ID**: Your AWS access key
4. **Secret Access Key**: Your AWS secret key
5. **Description**: AWS Credentials for ECS Deployment

### 3. Configure Global Tools

Navigate to **Manage Jenkins** → **Global Tool Configuration**

#### Maven Configuration

1. **Name**: Maven 3.9
2. **Install automatically**: Check
3. **Version**: 3.9.0 or higher

#### JDK Configuration

1. **Name**: JDK 17
2. **Install automatically**: Check
3. **Version**: OpenJDK 17

#### Docker Configuration

1. **Name**: Docker
2. **Install automatically**: Check
3. **Version**: Latest

### 4. Create Pipeline Job

1. Navigate to Jenkins dashboard
2. Click **New Item**
3. Enter name: `ecommerce-microservices-pipeline`
4. Select **Pipeline**
5. Click **OK**

#### Pipeline Configuration

**General:**
- ☑ GitHub project: `https://github.com/yourorg/ecommerce-microservices`
- ☑ Discard old builds: Keep last 10 builds

**Build Triggers:**
- ☑ GitHub hook trigger for GITScm polling
- ☑ Poll SCM: `H/5 * * * *` (every 5 minutes as fallback)

**Pipeline:**
- **Definition**: Pipeline script from SCM
- **SCM**: Git
- **Repository URL**: `https://github.com/yourorg/ecommerce-microservices.git`
- **Credentials**: Select your Git credentials
- **Branches to build**: `*/main`, `*/develop`, `*/release/*`
- **Script Path**: `Jenkinsfile`

## Pipeline Stages Explained

### 1. Checkout
- Checks out source code from Git
- Captures commit information

### 2. Build Shared Libraries
- Builds common libraries used by all services
- Installs them to local Maven repository

### 3. Build Services
- Builds all microservices in parallel
- Skips tests for faster builds
- Produces JAR files

### 4. Run Tests
- Executes unit tests for all services in parallel
- Runs property-based tests
- Publishes JUnit test results

### 5. Code Quality Analysis
- Runs SonarQube analysis (when configured)
- Only on main branch

### 6. Build Docker Images
- Builds Docker images for all services
- Tags with version, commit hash, and latest
- Only for main, develop, and release branches

### 7. Security Scan
- Scans Docker images for vulnerabilities
- Uses Trivy or similar tool (when configured)

### 8. Push Docker Images
- Pushes images to Docker registry
- Pushes all tags (version, commit, latest)

### 9. Deploy to Development
- Deploys to dev environment
- Triggered on develop branch

### 10. Deploy to Staging
- Deploys to staging environment
- Triggered on release/* branches

### 11. Deploy to Production
- Requires manual approval
- Deploys to production environment
- Triggered on main branch

### 12. Verify Deployment
- Waits for ECS services to stabilize
- Checks service health
- Rolls back on failure

## Environment-Specific Deployments

### Development Environment
- **Branch**: `develop`
- **Trigger**: Automatic on push
- **Approval**: Not required
- **Rollback**: Automatic on failure

### Staging Environment
- **Branch**: `release/*`
- **Trigger**: Automatic on push
- **Approval**: Not required
- **Rollback**: Automatic on failure

### Production Environment
- **Branch**: `main`
- **Trigger**: Manual approval required
- **Approval**: Required (15-minute timeout)
- **Rollback**: Manual

## Branching Strategy

```
main (production)
  ↑
  └── release/v1.0.0 (staging)
        ↑
        └── develop (development)
              ↑
              └── feature/new-feature (local)
```

### Workflow

1. **Feature Development**:
   ```bash
   git checkout -b feature/my-feature develop
   # Make changes
   git commit -m "Add new feature"
   git push origin feature/my-feature
   # Create PR to develop
   ```

2. **Development Deployment**:
   ```bash
   # After PR is merged to develop
   # Jenkins automatically deploys to dev environment
   ```

3. **Release Preparation**:
   ```bash
   git checkout -b release/v1.0.0 develop
   # Update version numbers
   git commit -m "Prepare release v1.0.0"
   git push origin release/v1.0.0
   # Jenkins automatically deploys to staging
   ```

4. **Production Deployment**:
   ```bash
   git checkout main
   git merge release/v1.0.0
   git tag v1.0.0
   git push origin main --tags
   # Jenkins requires manual approval for production
   ```

## Monitoring Pipeline

### View Pipeline Status

1. **Classic UI**: Navigate to job → Build History
2. **Blue Ocean**: Navigate to Blue Ocean → Select pipeline

### View Logs

```bash
# View console output
Jenkins UI → Build → Console Output

# View stage logs
Blue Ocean → Select build → Click on stage
```

### Pipeline Metrics

Monitor these metrics:
- Build success rate
- Average build time
- Test pass rate
- Deployment frequency
- Mean time to recovery (MTTR)

## Troubleshooting

### Build Failures

**Maven Build Fails:**
```bash
# Check Maven settings
mvn -version

# Clean and rebuild
mvn clean install -U
```

**Docker Build Fails:**
```bash
# Check Docker daemon
docker info

# Clean Docker cache
docker system prune -a
```

**Test Failures:**
```bash
# Run tests locally
mvn test -pl service-name

# Check test reports
cat service-name/target/surefire-reports/*.xml
```

### Deployment Failures

**ECS Deployment Fails:**
```bash
# Check ECS service status
aws ecs describe-services --cluster cluster-name --services service-name

# Check task logs
aws logs tail /ecs/service-name --follow
```

**Health Check Fails:**
```bash
# Check service health endpoint
curl http://service-url/actuator/health

# Check ECS task logs
aws ecs describe-tasks --cluster cluster-name --tasks task-id
```

### Common Issues

**Issue: Docker registry authentication fails**
```
Solution: Verify docker-registry-credentials in Jenkins
```

**Issue: AWS credentials invalid**
```
Solution: Verify aws-credentials in Jenkins and check IAM permissions
```

**Issue: Maven dependencies not found**
```
Solution: Run mvn dependency:purge-local-repository
```

**Issue: Port conflicts in Docker**
```
Solution: Check for running containers: docker ps
```

## Security Best Practices

1. **Credentials Management**:
   - Never hardcode credentials
   - Use Jenkins Credentials Store
   - Rotate credentials regularly

2. **Docker Security**:
   - Scan images for vulnerabilities
   - Use minimal base images
   - Run containers as non-root

3. **AWS Security**:
   - Use IAM roles with least privilege
   - Enable CloudTrail logging
   - Use VPC endpoints

4. **Pipeline Security**:
   - Require approval for production
   - Implement branch protection
   - Enable audit logging

## Performance Optimization

### Parallel Execution

The pipeline uses parallel stages for:
- Building services
- Running tests
- Building Docker images

### Caching

Optimize build times with:
- Maven dependency caching
- Docker layer caching
- Workspace caching

### Resource Allocation

Configure Jenkins agents:
```groovy
agent {
    label 'docker'
    customWorkspace '/var/jenkins/workspace/ecommerce'
}
```

## Notifications

### Slack Integration

Add to Jenkinsfile:
```groovy
post {
    success {
        slackSend(
            color: 'good',
            message: "Build ${env.BUILD_NUMBER} succeeded"
        )
    }
    failure {
        slackSend(
            color: 'danger',
            message: "Build ${env.BUILD_NUMBER} failed"
        )
    }
}
```

### Email Notifications

Configure in Jenkins:
- **Manage Jenkins** → **Configure System** → **E-mail Notification**

## Advanced Configuration

### Multi-Branch Pipeline

For automatic branch discovery:

1. Create **Multibranch Pipeline** job
2. Configure branch sources (GitHub, GitLab, etc.)
3. Set branch discovery strategy
4. Jenkins automatically creates jobs for branches

### Webhook Configuration

**GitHub Webhook:**
1. Go to repository → Settings → Webhooks
2. Add webhook: `http://jenkins-url/github-webhook/`
3. Select events: Push, Pull Request

**GitLab Webhook:**
1. Go to repository → Settings → Integrations
2. Add webhook: `http://jenkins-url/project/job-name`
3. Select events: Push, Merge Request

## Maintenance

### Regular Tasks

1. **Update plugins**: Monthly
2. **Review credentials**: Quarterly
3. **Clean old builds**: Weekly (automated)
4. **Update Jenkins**: Quarterly
5. **Review pipeline**: After major changes

### Backup

Backup these directories:
- `$JENKINS_HOME/jobs/`
- `$JENKINS_HOME/credentials.xml`
- `$JENKINS_HOME/config.xml`

## Next Steps

- Configure SonarQube for code quality
- Set up Trivy for security scanning
- Integrate with monitoring tools (Prometheus, Grafana)
- Implement blue-green deployments
- Add smoke tests after deployment
- Configure auto-rollback on failures

## Resources

- [Jenkins Documentation](https://www.jenkins.io/doc/)
- [Pipeline Syntax](https://www.jenkins.io/doc/book/pipeline/syntax/)
- [AWS ECS Plugin](https://plugins.jenkins.io/amazon-ecs/)
- [Docker Pipeline Plugin](https://plugins.jenkins.io/docker-workflow/)
