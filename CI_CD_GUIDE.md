# CI/CD Guide

This guide provides comprehensive information about the Continuous Integration and Continuous Deployment (CI/CD) pipeline for the E-commerce Microservices Platform.

## Overview

The CI/CD pipeline automates:
- Building microservices
- Running tests (unit tests and property-based tests)
- Building Docker images
- Pushing images to registry
- Deploying to AWS ECS
- Verifying deployments

## Pipeline Architecture

```
┌─────────────┐
│   GitHub    │
│  Repository │
└──────┬──────┘
       │ Push/PR
       ▼
┌─────────────┐
│   Jenkins   │
│   Pipeline  │
└──────┬──────┘
       │
       ├─► Build & Test
       ├─► Docker Build
       ├─► Security Scan
       ├─► Push to Registry
       └─► Deploy to ECS
            │
            ├─► Dev (develop branch)
            ├─► Staging (release/* branches)
            └─► Production (main branch, manual approval)
```

## Environments

### Development
- **Branch**: `develop`
- **Deployment**: Automatic on push
- **Approval**: Not required
- **URL**: `https://dev.ecommerce-platform.com`
- **Purpose**: Integration testing and feature validation

### Staging
- **Branch**: `release/*`
- **Deployment**: Automatic on push
- **Approval**: Not required
- **URL**: `https://staging.ecommerce-platform.com`
- **Purpose**: Pre-production testing and QA

### Production
- **Branch**: `main`
- **Deployment**: Manual approval required
- **Approval**: Required (15-minute timeout)
- **URL**: `https://ecommerce-platform.com`
- **Purpose**: Live production environment

## Git Workflow

### Feature Development

```bash
# Create feature branch from develop
git checkout develop
git pull origin develop
git checkout -b feature/add-payment-gateway

# Make changes and commit
git add .
git commit -m "feat: add payment gateway integration"

# Push and create PR
git push origin feature/add-payment-gateway
# Create Pull Request to develop branch
```

### Release Process

```bash
# Create release branch from develop
git checkout develop
git pull origin develop
git checkout -b release/v1.2.0

# Update version numbers
# Update CHANGELOG.md
git commit -m "chore: prepare release v1.2.0"

# Push release branch
git push origin release/v1.2.0
# Jenkins automatically deploys to staging

# After testing in staging, merge to main
git checkout main
git merge release/v1.2.0
git tag v1.2.0
git push origin main --tags
# Jenkins requires manual approval for production
```

### Hotfix Process

```bash
# Create hotfix branch from main
git checkout main
git pull origin main
git checkout -b hotfix/fix-payment-bug

# Fix the issue
git add .
git commit -m "fix: resolve payment processing bug"

# Push and create PR to main
git push origin hotfix/fix-payment-bug
# Create Pull Request to main branch

# After merge, also merge back to develop
git checkout develop
git merge hotfix/fix-payment-bug
git push origin develop
```

## Pipeline Stages

### 1. Checkout
- Clones repository
- Captures commit information
- Sets up workspace

### 2. Build Shared Libraries
- Builds common libraries
- Installs to Maven repository
- Required by all services

### 3. Build Services (Parallel)
- Builds all 5 microservices simultaneously
- Skips tests for faster builds
- Produces JAR artifacts

### 4. Run Tests (Parallel)
- Executes unit tests
- Runs property-based tests (jqwik)
- Publishes JUnit test results
- Fails pipeline if tests fail

### 5. Code Quality Analysis
- Runs SonarQube analysis (optional)
- Checks code coverage
- Identifies code smells
- Only on main branch

### 6. Build Docker Images (Parallel)
- Builds Docker images for all services
- Uses multi-stage builds for optimization
- Tags with version, commit hash, and latest
- Only for main, develop, and release branches

### 7. Security Scan
- Scans Docker images for vulnerabilities
- Uses Trivy or similar tool
- Fails on critical vulnerabilities
- Only on main and develop branches

### 8. Push Docker Images
- Authenticates with Docker registry
- Pushes all image tags
- Verifies successful push

### 9. Deploy to Environment
- Updates ECS task definitions
- Deploys new containers
- Waits for service stabilization
- Environment depends on branch

### 10. Verify Deployment
- Checks service health
- Verifies running task count
- Tests health endpoints
- Rolls back on failure

## Docker Registry

### Configuration

The pipeline supports multiple Docker registries:

**Docker Hub:**
```groovy
DOCKER_REGISTRY = "docker.io/yourorg"
```

**AWS ECR:**
```groovy
DOCKER_REGISTRY = "123456789.dkr.ecr.us-east-1.amazonaws.com"
```

**Private Registry:**
```groovy
DOCKER_REGISTRY = "registry.yourcompany.com"
```

### Image Tagging Strategy

Each build produces three tags:
1. **Build number**: `product-service:123`
2. **Git commit**: `product-service:abc1234`
3. **Latest**: `product-service:latest`

Example:
```
yourorg/product-service:123
yourorg/product-service:abc1234
yourorg/product-service:latest
```

## AWS ECS Deployment

### Task Definition Updates

The pipeline automatically:
1. Fetches current task definition
2. Updates container image
3. Registers new task definition revision
4. Updates ECS service
5. Forces new deployment

### Service Update Process

```
Current State → New Task Definition → Rolling Update → Verification
     ↓                    ↓                  ↓              ↓
  Running v1.0      Register v1.1      Deploy v1.1    Check Health
```

### Rollback Strategy

If deployment fails:
1. Pipeline detects failure
2. Stops deployment
3. Keeps previous version running
4. Sends failure notification
5. Manual intervention required

## Monitoring and Notifications

### Build Status

Monitor builds at:
- Jenkins UI: `http://jenkins.yourcompany.com/job/ecommerce-microservices`
- Blue Ocean: `http://jenkins.yourcompany.com/blue/organizations/jenkins/ecommerce-microservices`

### Notifications

Configure notifications in Jenkinsfile:

**Slack:**
```groovy
slackSend(
    color: 'good',
    message: "Build ${env.BUILD_NUMBER} succeeded"
)
```

**Email:**
```groovy
emailext(
    subject: "Build ${env.BUILD_NUMBER} - ${currentBuild.result}",
    body: "Check console output at ${env.BUILD_URL}",
    to: "team@yourcompany.com"
)
```

## Local Testing

### Test Pipeline Locally

```bash
# Build all services
./scripts/build-all.sh

# Build with Docker images
./scripts/build-all.sh --docker

# Build and push to registry
./scripts/build-all.sh --docker --push --registry yourorg

# Run tests
mvn test

# Start services locally
docker-compose up
```

### Test Deployment Script

```bash
# Test ECS deployment script
./scripts/deploy-to-ecs.sh dev product-service 1.0.0
```

## Troubleshooting

### Build Failures

**Maven build fails:**
```bash
# Check Maven version
mvn -version

# Clean and rebuild
mvn clean install -U

# Skip tests temporarily
mvn clean install -DskipTests
```

**Docker build fails:**
```bash
# Check Docker daemon
docker info

# Build with no cache
docker build --no-cache -f service/Dockerfile .

# Check disk space
docker system df
```

### Test Failures

**Unit tests fail:**
```bash
# Run specific test
mvn test -Dtest=TestClassName

# Run with debug output
mvn test -X

# Check test reports
cat service/target/surefire-reports/*.xml
```

**Property-based tests fail:**
```bash
# Check jqwik database
cat service/.jqwik-database

# Run with more iterations
mvn test -Djqwik.tries=1000

# Run specific property test
mvn test -Dtest=PropertyTestClassName
```

### Deployment Failures

**ECS deployment fails:**
```bash
# Check ECS service status
aws ecs describe-services \
    --cluster ecommerce-microservices-prod \
    --services product-service-prod

# Check task logs
aws logs tail /ecs/product-service-prod --follow

# Check service events
aws ecs describe-services \
    --cluster ecommerce-microservices-prod \
    --services product-service-prod \
    --query 'services[0].events[:10]'
```

**Health check fails:**
```bash
# Test health endpoint
curl http://service-url/actuator/health

# Check container logs
docker logs container-id

# Check ECS task definition
aws ecs describe-task-definition \
    --task-definition product-service-prod
```

### Common Issues

**Issue: Docker registry authentication fails**
```
Solution:
1. Verify credentials in Jenkins
2. Test login manually: docker login registry-url
3. Check credential expiration
```

**Issue: AWS credentials invalid**
```
Solution:
1. Verify AWS credentials in Jenkins
2. Check IAM permissions
3. Test AWS CLI: aws sts get-caller-identity
```

**Issue: ECS service won't stabilize**
```
Solution:
1. Check task logs for errors
2. Verify security group rules
3. Check target group health checks
4. Verify task definition resources
```

## Security Best Practices

### Credentials Management

1. **Never commit credentials**
   - Use Jenkins Credentials Store
   - Use AWS Secrets Manager
   - Use environment variables

2. **Rotate credentials regularly**
   - Docker registry tokens: Every 90 days
   - AWS access keys: Every 90 days
   - Database passwords: Every 180 days

3. **Use least privilege**
   - IAM roles with minimal permissions
   - Service accounts with specific access
   - Network security groups

### Image Security

1. **Scan images for vulnerabilities**
   ```bash
   trivy image yourorg/product-service:latest
   ```

2. **Use minimal base images**
   - Alpine Linux for smaller attack surface
   - Distroless images for production

3. **Run as non-root user**
   - All Dockerfiles use non-root user
   - Verify: `docker run --rm image whoami`

### Pipeline Security

1. **Branch protection**
   - Require PR reviews
   - Require status checks
   - Restrict force pushes

2. **Approval gates**
   - Manual approval for production
   - Automated approval for dev/staging

3. **Audit logging**
   - Enable Jenkins audit log
   - Enable AWS CloudTrail
   - Monitor deployment events

## Performance Optimization

### Build Performance

1. **Parallel execution**
   - Services build in parallel
   - Tests run in parallel
   - Docker images build in parallel

2. **Caching**
   - Maven dependency caching
   - Docker layer caching
   - Workspace caching

3. **Resource allocation**
   - Allocate sufficient memory to Jenkins
   - Use dedicated build agents
   - Scale agents based on load

### Deployment Performance

1. **Rolling updates**
   - ECS performs rolling updates
   - Minimizes downtime
   - Gradual traffic shift

2. **Health checks**
   - Configure appropriate timeouts
   - Set reasonable intervals
   - Define proper thresholds

3. **Auto-scaling**
   - Configure ECS auto-scaling
   - Set appropriate metrics
   - Define min/max capacity

## Metrics and KPIs

### Build Metrics

- **Build success rate**: Target > 95%
- **Average build time**: Target < 15 minutes
- **Test pass rate**: Target > 99%
- **Code coverage**: Target > 80%

### Deployment Metrics

- **Deployment frequency**: Track per environment
- **Lead time**: Commit to production
- **Mean time to recovery (MTTR)**: Target < 1 hour
- **Change failure rate**: Target < 5%

### Monitoring

Track these metrics in:
- Jenkins build history
- AWS CloudWatch
- Custom dashboards (Grafana)
- Application monitoring (New Relic, Datadog)

## Next Steps

1. **Set up monitoring**
   - Configure CloudWatch alarms
   - Set up Prometheus/Grafana
   - Integrate with PagerDuty

2. **Implement blue-green deployment**
   - Zero-downtime deployments
   - Instant rollback capability
   - A/B testing support

3. **Add smoke tests**
   - Post-deployment validation
   - Critical path testing
   - Automated rollback on failure

4. **Implement canary deployments**
   - Gradual traffic shift
   - Monitor error rates
   - Automatic rollback

5. **Set up disaster recovery**
   - Multi-region deployment
   - Database replication
   - Backup and restore procedures

## Resources

- [Jenkins Documentation](https://www.jenkins.io/doc/)
- [Docker Best Practices](https://docs.docker.com/develop/dev-best-practices/)
- [AWS ECS Documentation](https://docs.aws.amazon.com/ecs/)
- [GitFlow Workflow](https://www.atlassian.com/git/tutorials/comparing-workflows/gitflow-workflow)
- [Semantic Versioning](https://semver.org/)
