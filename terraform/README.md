# E-commerce Microservices Platform - Terraform Infrastructure

Infrastructure as Code (IaC) for deploying a production-ready microservices platform on AWS using Terraform.

## Terraform Features Implemented

### 1. **Modular Architecture**

#### Reusable Modules
- **networking** - VPC, subnets, NAT gateways, security groups
- **rds** - PostgreSQL database instances with backups
- **msk** - Managed Kafka cluster configuration
- **ecs** - ECS Fargate cluster and service definitions
- **load-balancer** - Application Load Balancer with target groups
- **s3-cloudfront** - Static website hosting with CDN
- **monitoring** - CloudWatch logs, metrics, and alarms

#### Module Benefits
- Code reusability across environments
- Consistent infrastructure patterns
- Easier testing and validation
- Simplified maintenance

### 2. **State Management**

#### Remote State Backend
- **S3 Backend** for state storage
- **DynamoDB** for state locking
- **State Encryption** at rest
- **Versioning** enabled for rollback capability

#### Workspace Management
- **Multiple Workspaces** (dev, staging, prod)
- **Isolated State** per environment
- **Workspace-specific Variables**

### 3. **Variable Management**

#### Input Variables
- **Type Constraints** for validation
- **Default Values** for optional parameters
- **Descriptions** for documentation
- **Validation Rules** for complex constraints

#### Variable Files
- **Environment-specific** tfvars files
- **Sensitive Variables** via environment variables
- **Variable Precedence** handling

### 4. **Resource Dependencies**

#### Implicit Dependencies
- Automatic dependency graph construction
- Resource creation ordering
- Parallel resource creation where possible

#### Explicit Dependencies
- `depends_on` for complex dependencies
- Module dependencies
- Data source dependencies

### 5. **Data Sources**

#### AWS Data Sources
- **Availability Zones** for multi-AZ deployment
- **AMI Lookups** for latest images
- **VPC Information** for existing resources
- **IAM Policy Documents** for role creation

### 6. **Provisioners & Lifecycle**

#### Lifecycle Rules
- **create_before_destroy** for zero-downtime updates
- **prevent_destroy** for critical resources
- **ignore_changes** for externally managed attributes

### 7. **Output Values**

#### Exported Outputs
- **ALB DNS Name** for API access
- **CloudFront Domain** for frontend
- **Database Endpoints** for connection strings
- **Kafka Bootstrap Brokers** for messaging

#### Output Usage
- Cross-module references
- External tool integration
- Documentation generation

### 8. **Dynamic Blocks**

#### Dynamic Configuration
- **Dynamic Security Group Rules**
- **Dynamic Target Group Attachments**
- **Dynamic Subnet Associations**
- **Conditional Resource Creation**

### 9. **Count & For Each**

#### Resource Iteration
- **count** for multiple similar resources
- **for_each** for map-based resources
- **Dynamic Resource Naming**
- **Index-based Configuration**

### 10. **Terraform Functions**

#### Built-in Functions Used
- **lookup()** - Map value retrieval
- **merge()** - Map merging
- **concat()** - List concatenation
- **format()** - String formatting
- **cidrsubnet()** - CIDR calculation
- **element()** - List element access
- **length()** - Collection length
- **toset()** - Type conversion

### 11. **Locals**

#### Local Values
- **Computed Values** for reuse
- **Tag Standardization**
- **Name Prefixing**
- **Complex Expressions**

### 12. **Conditional Expressions**

#### Ternary Operators
- **Environment-based Configuration**
- **Feature Flags**
- **Resource Sizing**
- **Multi-AZ Decisions**

## Architecture Overview

### AWS Resources Deployed
- **VPC**: Multi-AZ VPC with public, private, and database subnets
- **ECS Fargate**: Containerized microservices (5 services)
- **RDS PostgreSQL**: 4 separate database instances
- **MSK (Kafka)**: 3-broker Kafka cluster
- **Application Load Balancer**: Path-based routing
- **S3 + CloudFront**: Frontend hosting and CDN
- **CloudWatch**: Logging, metrics, and alarms
- **X-Ray**: Distributed tracing
- **IAM**: Roles and policies for services
- **Security Groups**: Network access control

## Prerequisites

1. **AWS CLI** configured with appropriate credentials
2. **Terraform** >= 1.0 installed
3. **Docker images** built and pushed to ECR (or Docker Hub)
4. **S3 bucket** for Terraform state (create manually first)
5. **DynamoDB table** for state locking (create manually first)

## Initial Setup

### 1. Create S3 Backend Resources

```bash
# Create S3 bucket for Terraform state
aws s3api create-bucket \
  --bucket ecommerce-terraform-state \
  --region us-east-1

# Enable versioning
aws s3api put-bucket-versioning \
  --bucket ecommerce-terraform-state \
  --versioning-configuration Status=Enabled

# Enable encryption
aws s3api put-bucket-encryption \
  --bucket ecommerce-terraform-state \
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

### 2. Build and Push Docker Images

```bash
# Build all services
cd ..
make build-all

# Tag and push to ECR (replace with your ECR URLs)
docker tag product-service:latest <account-id>.dkr.ecr.us-east-1.amazonaws.com/product-service:latest
docker push <account-id>.dkr.ecr.us-east-1.amazonaws.com/product-service:latest

# Repeat for other services...
```

### 3. Update Environment Variables

Update the `terraform.tfvars` files in `environments/*/` with your Docker image URLs.

## Deployment

### Development Environment

```bash
cd terraform

# Initialize Terraform
terraform init

# Select workspace (or create if it doesn't exist)
terraform workspace new dev || terraform workspace select dev

# Plan deployment
terraform plan -var-file=environments/dev/terraform.tfvars

# Apply configuration
export TF_VAR_db_password="your-secure-password"
terraform apply -var-file=environments/dev/terraform.tfvars
```

### Staging Environment

```bash
terraform workspace new staging || terraform workspace select staging
export TF_VAR_db_password="your-secure-password"
terraform apply -var-file=environments/staging/terraform.tfvars
```

### Production Environment

```bash
terraform workspace new prod || terraform workspace select prod
export TF_VAR_db_password="your-secure-password"
terraform apply -var-file=environments/prod/terraform.tfvars
```

## Module Structure

```
terraform/
├── main.tf                    # Root module configuration
├── variables.tf               # Input variables
├── outputs.tf                 # Output values
├── terraform.tf               # Provider and backend configuration
├── environments/              # Environment-specific configurations
│   ├── dev/
│   ├── staging/
│   └── prod/
└── modules/                   # Reusable modules
    ├── networking/            # VPC, subnets, NAT gateways
    ├── rds/                   # PostgreSQL databases
    ├── msk/                   # Kafka cluster
    ├── ecs/                   # ECS cluster and services
    ├── load-balancer/         # Application Load Balancer
    ├── s3-cloudfront/         # Frontend hosting
    └── monitoring/            # CloudWatch and X-Ray
```

## Key Resources

### Networking
- VPC with 3 availability zones
- Public subnets for ALB
- Private subnets for ECS tasks
- Database subnets for RDS
- NAT Gateways for outbound connectivity

### Compute
- ECS Fargate cluster
- 5 microservices with auto-scaling
- Task definitions with health checks
- IAM roles for task execution

### Data
- 4 RDS PostgreSQL instances (one per service)
- Multi-AZ deployment in production
- Automated backups and encryption
- Performance Insights enabled

### Messaging
- MSK Kafka cluster with 3 brokers
- TLS encryption in transit
- KMS encryption at rest
- CloudWatch logging

### Load Balancing
- Application Load Balancer
- Path-based routing rules
- Health checks for all services
- HTTPS support (certificate required)

### Frontend
- S3 bucket for static assets
- CloudFront distribution
- Origin Access Identity for security
- SPA routing support

### Monitoring
- CloudWatch Logs for all services
- CloudWatch Metrics and Dashboards
- CloudWatch Alarms with SNS notifications
- X-Ray distributed tracing

## Outputs

After deployment, Terraform outputs:
- ALB DNS name (for API access)
- CloudFront domain (for frontend)
- Database endpoints (for connection strings)
- Kafka bootstrap brokers

```bash
# View outputs
terraform output

# Get specific output
terraform output alb_dns_name
```

## Updating Services

To update a service with a new Docker image:

1. Build and push new image
2. Update image tag in `terraform.tfvars`
3. Run `terraform apply`

ECS will perform a rolling update with zero downtime.

## Monitoring

### CloudWatch Dashboard
Access the dashboard in AWS Console:
- Navigate to CloudWatch > Dashboards
- Select `ecommerce-{environment}`

### Logs
View logs in CloudWatch Logs:
- `/ecs/product-service-{environment}`
- `/ecs/order-service-{environment}`
- `/ecs/inventory-service-{environment}`
- `/ecs/payment-service-{environment}`
- `/ecs/notification-service-{environment}`

### X-Ray Traces
View distributed traces:
- Navigate to X-Ray > Service Map
- Filter by group: `ecommerce-{environment}`

## Cleanup

To destroy all resources:

```bash
# Make sure you're in the correct workspace
terraform workspace select dev

# Destroy infrastructure
terraform destroy -var-file=environments/dev/terraform.tfvars
```

**Warning**: This will delete all resources including databases. Make sure to backup data first.

## Security Considerations

1. **Secrets Management**: Use AWS Secrets Manager for sensitive data
2. **Database Passwords**: Never commit passwords to version control
3. **IAM Roles**: Follow principle of least privilege
4. **Network Security**: Services in private subnets, no public access
5. **Encryption**: All data encrypted at rest and in transit
6. **VPC Flow Logs**: Network traffic monitoring enabled

## Cost Optimization

### Development
- Single-AZ deployment
- Smaller instance sizes (t3.micro for RDS, t3.small for Kafka)
- Single task per service
- Minimal log retention (7 days)

### Production
- Multi-AZ deployment
- Larger instance sizes for performance
- Multiple tasks with auto-scaling
- Extended log retention
- Enhanced monitoring

## Troubleshooting

### ECS Tasks Not Starting
- Check CloudWatch Logs for container errors
- Verify Docker images are accessible
- Check security group rules
- Verify IAM role permissions

### Database Connection Issues
- Verify security group allows traffic from ECS tasks
- Check database endpoint in environment variables
- Verify credentials are correct

### Kafka Connection Issues
- Verify MSK cluster is running
- Check security group rules
- Verify bootstrap brokers endpoint
- Check TLS configuration

### ALB Health Checks Failing
- Verify health check endpoint exists (`/actuator/health`)
- Check service is listening on port 8080
- Review CloudWatch Logs for errors

## Additional Resources

- [AWS ECS Documentation](https://docs.aws.amazon.com/ecs/)
- [AWS MSK Documentation](https://docs.aws.amazon.com/msk/)
- [Terraform AWS Provider](https://registry.terraform.io/providers/hashicorp/aws/latest/docs)
- [Project Documentation](../README.md)
