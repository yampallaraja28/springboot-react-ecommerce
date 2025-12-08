# AWS Deployment Guide - E-commerce Microservices Platform

This guide provides step-by-step instructions for deploying the e-commerce microservices platform to AWS using Terraform.

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [AWS Account Setup](#aws-account-setup)
3. [Build Docker Images](#build-docker-images)
4. [Configure Terraform](#configure-terraform)
5. [Deploy Infrastructure](#deploy-infrastructure)
6. [Deploy Frontend](#deploy-frontend)
7. [Verify Deployment](#verify-deployment)
8. [Post-Deployment Configuration](#post-deployment-configuration)
9. [Monitoring and Maintenance](#monitoring-and-maintenance)
10. [Troubleshooting](#troubleshooting)

## Prerequisites

### Required Tools

- **AWS CLI** (v2.x or later)
- **Terraform** (v1.0 or later)
- **Docker** (v20.x or later)
- **Maven** (v3.8 or later) for Java services
- **Node.js** (v18.x or later) for frontend
- **Git**

### AWS Account Requirements

- AWS account with appropriate permissions
- IAM user with programmatic access
- Permissions for: EC2, ECS, RDS, MSK, S3, CloudFront, CloudWatch, IAM, VPC

## AWS Account Setup

### 1. Configure AWS CLI

```bash
# Configure AWS credentials
aws configure

# Enter your credentials:
# AWS Access Key ID: YOUR_ACCESS_KEY
# AWS Secret Access Key: YOUR_SECRET_KEY
# Default region name: us-east-1
# Default output format: json

# Verify configuration
aws sts get-caller-identity
```

### 2. Create ECR Repositories

```bash
# Create ECR repositories for each service
aws ecr create-repository --repository-name product-service --region us-east-1
aws ecr create-repository --repository-name order-service --region us-east-1
aws ecr create-repository --repository-name inventory-service --region us-east-1
aws ecr create-repository --repository-name payment-service --region us-east-1
aws ecr create-repository --repository-name notification-service --region us-east-1

# Get ECR login credentials
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin <account-id>.dkr.ecr.us-east-1.amazonaws.com
```

### 3. Create Terraform State Backend

```bash
# Create S3 bucket for Terraform state
aws s3api create-bucket \
  --bucket ecommerce-terraform-state-$(date +%s) \
  --region us-east-1

# Enable versioning
aws s3api put-bucket-versioning \
  --bucket ecommerce-terraform-state-$(date +%s) \
  --versioning-configuration Status=Enabled

# Enable encryption
aws s3api put-bucket-encryption \
  --bucket ecommerce-terraform-state-$(date +%s) \
  --server-side-encryption-configuration '{
    "Rules": [{
      "ApplyServerSideEncryptionByDefault": {
        "SSEAlgorithm": "AES256"
      }
    }]
  }'

# Create DynamoDB table for state locking
aws dynamodb create-table \
  --table-name ecommerce-terraform-locks \
  --attribute-definitions AttributeName=LockID,AttributeType=S \
  --key-schema AttributeName=LockID,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST \
  --region us-east-1
```

## Build Docker Images

### 1. Build Backend Services

```bash
# Build all services using Maven
cd /path/to/project
make build-all

# Or build individually
cd product-service
mvn clean package -DskipTests
docker build -t product-service:latest .

cd ../order-service
mvn clean package -DskipTests
docker build -t order-service:latest .

cd ../inventory-service
mvn clean package -DskipTests
docker build -t inventory-service:latest .

cd ../payment-service
mvn clean package -DskipTests
docker build -t payment-service:latest .

cd ../notification-service
mvn clean package -DskipTests
docker build -t notification-service:latest .
```

### 2. Tag and Push to ECR

```bash
# Set your AWS account ID
export AWS_ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)
export AWS_REGION=us-east-1
export ECR_REGISTRY=${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com

# Tag and push each service
docker tag product-service:latest ${ECR_REGISTRY}/product-service:latest
docker push ${ECR_REGISTRY}/product-service:latest

docker tag order-service:latest ${ECR_REGISTRY}/order-service:latest
docker push ${ECR_REGISTRY}/order-service:latest

docker tag inventory-service:latest ${ECR_REGISTRY}/inventory-service:latest
docker push ${ECR_REGISTRY}/inventory-service:latest

docker tag payment-service:latest ${ECR_REGISTRY}/payment-service:latest
docker push ${ECR_REGISTRY}/payment-service:latest

docker tag notification-service:latest ${ECR_REGISTRY}/notification-service:latest
docker push ${ECR_REGISTRY}/notification-service:latest
```

## Configure Terraform

### 1. Update Backend Configuration

Edit `terraform/terraform.tf` and update the S3 bucket name:

```hcl
backend "s3" {
  bucket         = "ecommerce-terraform-state-YOUR_TIMESTAMP"
  key            = "terraform.tfstate"
  region         = "us-east-1"
  encrypt        = true
  dynamodb_table = "ecommerce-terraform-locks"
}
```

### 2. Update Environment Configuration

Edit `terraform/environments/dev/terraform.tfvars`:

```hcl
environment = "dev"
aws_region  = "us-east-1"

vpc_cidr           = "10.0.0.0/16"
availability_zones = ["us-east-1a", "us-east-1b", "us-east-1c"]

enable_multi_az            = false
enable_deletion_protection = false

# Update with your ECR image URLs
product_service_image      = "<account-id>.dkr.ecr.us-east-1.amazonaws.com/product-service:latest"
order_service_image        = "<account-id>.dkr.ecr.us-east-1.amazonaws.com/order-service:latest"
inventory_service_image    = "<account-id>.dkr.ecr.us-east-1.amazonaws.com/inventory-service:latest"
payment_service_image      = "<account-id>.dkr.ecr.us-east-1.amazonaws.com/payment-service:latest"
notification_service_image = "<account-id>.dkr.ecr.us-east-1.amazonaws.com/notification-service:latest"
```

### 3. Set Database Password

```bash
# Generate a secure password
export TF_VAR_db_password=$(openssl rand -base64 32)

# Or set your own
export TF_VAR_db_password="YourSecurePassword123!"

# Store in AWS Secrets Manager (recommended)
aws secretsmanager create-secret \
  --name ecommerce-db-password-dev \
  --secret-string "$TF_VAR_db_password" \
  --region us-east-1
```

## Deploy Infrastructure

### 1. Initialize Terraform

```bash
cd terraform

# Initialize Terraform
terraform init

# Verify initialization
terraform version
```

### 2. Create Workspace

```bash
# Create development workspace
terraform workspace new dev

# Or select existing workspace
terraform workspace select dev

# List workspaces
terraform workspace list
```

### 3. Plan Deployment

```bash
# Review planned changes
terraform plan -var-file=environments/dev/terraform.tfvars

# Save plan to file
terraform plan -var-file=environments/dev/terraform.tfvars -out=tfplan
```

### 4. Apply Configuration

```bash
# Apply infrastructure changes
terraform apply -var-file=environments/dev/terraform.tfvars

# Or apply saved plan
terraform apply tfplan

# This will take 15-20 minutes to complete
```

### 5. Capture Outputs

```bash
# View all outputs
terraform output

# Save important outputs
export ALB_DNS=$(terraform output -raw alb_dns_name)
export CLOUDFRONT_DOMAIN=$(terraform output -raw cloudfront_domain_name)
export FRONTEND_BUCKET=$(terraform output -raw frontend_bucket_name)

echo "ALB DNS: $ALB_DNS"
echo "CloudFront Domain: $CLOUDFRONT_DOMAIN"
echo "Frontend Bucket: $FRONTEND_BUCKET"
```

## Deploy Frontend

### 1. Build Frontend

```bash
cd ecommerce-frontend

# Install dependencies
npm install

# Update API endpoint in .env
cat > .env.production << EOF
REACT_APP_API_URL=http://${ALB_DNS}
REACT_APP_ENVIRONMENT=production
EOF

# Build production bundle
npm run build
```

### 2. Upload to S3

```bash
# Sync build files to S3
aws s3 sync build/ s3://${FRONTEND_BUCKET}/ --delete

# Set proper content types
aws s3 cp build/index.html s3://${FRONTEND_BUCKET}/index.html \
  --content-type "text/html" \
  --cache-control "no-cache"
```

### 3. Invalidate CloudFront Cache

```bash
# Get CloudFront distribution ID
export DISTRIBUTION_ID=$(terraform output -raw cloudfront_distribution_id)

# Create invalidation
aws cloudfront create-invalidation \
  --distribution-id $DISTRIBUTION_ID \
  --paths "/*"
```

## Verify Deployment

### 1. Check ECS Services

```bash
# List ECS services
aws ecs list-services --cluster ecommerce-microservices-dev

# Check service status
aws ecs describe-services \
  --cluster ecommerce-microservices-dev \
  --services product-service order-service inventory-service payment-service notification-service
```

### 2. Test API Endpoints

```bash
# Test Product Service
curl http://${ALB_DNS}/api/products

# Test Order Service
curl http://${ALB_DNS}/api/cart/test-user

# Test Inventory Service
curl http://${ALB_DNS}/api/inventory/1

# Test Payment Service
curl -X POST http://${ALB_DNS}/api/payments \
  -H "Content-Type: application/json" \
  -d '{"orderId":"test","amount":100.00,"paymentMethod":"credit_card"}'
```

### 3. Access Frontend

```bash
# Open frontend in browser
echo "Frontend URL: https://${CLOUDFRONT_DOMAIN}"

# Or use curl
curl -I https://${CLOUDFRONT_DOMAIN}
```

### 4. Check Logs

```bash
# View Product Service logs
aws logs tail /ecs/product-service-dev --follow

# View Order Service logs
aws logs tail /ecs/order-service-dev --follow
```

## Post-Deployment Configuration

### 1. Configure SNS Notifications

```bash
# Get SNS topic ARN
export SNS_TOPIC_ARN=$(aws sns list-topics --query 'Topics[?contains(TopicArn, `ecommerce-alarms-dev`)].TopicArn' --output text)

# Subscribe email to alarms
aws sns subscribe \
  --topic-arn $SNS_TOPIC_ARN \
  --protocol email \
  --notification-endpoint your-email@example.com

# Confirm subscription via email
```

### 2. Initialize Databases

```bash
# Connect to Product Service database
export PRODUCT_DB_ENDPOINT=$(terraform output -raw product_db_endpoint)

# Run database migrations (if using Flyway/Liquibase)
# Or manually create initial data
```

### 3. Configure Custom Domain (Optional)

```bash
# Create Route 53 hosted zone
aws route53 create-hosted-zone --name example.com --caller-reference $(date +%s)

# Create A record for ALB
# Create CNAME record for CloudFront
```

## Monitoring and Maintenance

### 1. CloudWatch Dashboard

Access the dashboard:
1. Go to AWS Console > CloudWatch > Dashboards
2. Select `ecommerce-dev`
3. View metrics for all services

### 2. Set Up Alarms

Alarms are automatically created for:
- ECS service CPU/Memory utilization
- ALB response time and error rates
- RDS CPU utilization
- Kafka cluster metrics

### 3. View X-Ray Traces

1. Go to AWS Console > X-Ray > Service Map
2. Filter by group: `ecommerce-dev`
3. View distributed traces and performance

### 4. Regular Maintenance

```bash
# Update services with new images
terraform apply -var-file=environments/dev/terraform.tfvars

# Scale services manually
aws ecs update-service \
  --cluster ecommerce-microservices-dev \
  --service product-service \
  --desired-count 3

# Backup databases
aws rds create-db-snapshot \
  --db-instance-identifier ecommerce-product-db-dev \
  --db-snapshot-identifier product-db-backup-$(date +%Y%m%d)
```

## Troubleshooting

### ECS Tasks Not Starting

```bash
# Check task status
aws ecs describe-tasks \
  --cluster ecommerce-microservices-dev \
  --tasks $(aws ecs list-tasks --cluster ecommerce-microservices-dev --service-name product-service --query 'taskArns[0]' --output text)

# Check CloudWatch Logs
aws logs tail /ecs/product-service-dev --follow

# Common issues:
# - Docker image not found: Verify ECR image URL
# - Database connection failed: Check security groups
# - Out of memory: Increase task memory
```

### Database Connection Issues

```bash
# Test database connectivity from ECS task
aws ecs execute-command \
  --cluster ecommerce-microservices-dev \
  --task <task-id> \
  --container product-service \
  --interactive \
  --command "/bin/bash"

# Inside container:
nc -zv <db-endpoint> 5432
```

### Kafka Connection Issues

```bash
# Check MSK cluster status
aws kafka describe-cluster --cluster-arn <cluster-arn>

# Verify bootstrap brokers
terraform output kafka_bootstrap_brokers

# Check security group rules
aws ec2 describe-security-groups --group-ids <msk-sg-id>
```

### High Costs

```bash
# Check resource usage
aws ce get-cost-and-usage \
  --time-period Start=2024-01-01,End=2024-01-31 \
  --granularity MONTHLY \
  --metrics BlendedCost \
  --group-by Type=SERVICE

# Optimize:
# - Stop unused services
# - Reduce RDS instance sizes
# - Use smaller Kafka brokers
# - Enable auto-scaling
```

## Cleanup

To destroy all resources:

```bash
cd terraform

# Make sure you're in the correct workspace
terraform workspace select dev

# Destroy infrastructure
terraform destroy -var-file=environments/dev/terraform.tfvars

# Confirm with 'yes'
```

**Warning**: This will permanently delete all resources including databases. Backup data first!

## Next Steps

1. **Set up CI/CD**: Configure Jenkins pipeline for automated deployments
2. **Enable HTTPS**: Add SSL certificate to ALB and CloudFront
3. **Custom Domain**: Configure Route 53 with custom domain
4. **Enhanced Monitoring**: Add custom metrics and dashboards
5. **Backup Strategy**: Implement automated backup and restore procedures
6. **Disaster Recovery**: Set up multi-region deployment
7. **Security Hardening**: Implement WAF, GuardDuty, and Security Hub

## Support

For issues or questions:
- Check CloudWatch Logs for error messages
- Review Terraform state: `terraform show`
- Consult AWS documentation
- Review project documentation in `/docs`
