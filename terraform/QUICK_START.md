# Quick Start Guide - Terraform Deployment

This is a condensed guide for quickly deploying the infrastructure. For detailed instructions, see [AWS_DEPLOYMENT_GUIDE.md](../AWS_DEPLOYMENT_GUIDE.md).

## Prerequisites Checklist

- [ ] AWS CLI configured
- [ ] Terraform installed
- [ ] Docker images built and pushed to ECR
- [ ] S3 bucket created for Terraform state
- [ ] DynamoDB table created for state locking

## Quick Deploy (Development)

### 1. One-Time Setup

```bash
# Set your AWS account ID
export AWS_ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)

# Create ECR repositories
for service in product order inventory payment notification; do
  aws ecr create-repository --repository-name ${service}-service --region us-east-1
done

# Create Terraform backend
aws s3api create-bucket --bucket ecommerce-terraform-state-$(date +%s) --region us-east-1
aws dynamodb create-table --table-name ecommerce-terraform-locks \
  --attribute-definitions AttributeName=LockID,AttributeType=S \
  --key-schema AttributeName=LockID,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST --region us-east-1
```

### 2. Build and Push Images

```bash
# Login to ECR
aws ecr get-login-password --region us-east-1 | \
  docker login --username AWS --password-stdin ${AWS_ACCOUNT_ID}.dkr.ecr.us-east-1.amazonaws.com

# Build and push (from project root)
make build-all

for service in product order inventory payment notification; do
  docker tag ${service}-service:latest ${AWS_ACCOUNT_ID}.dkr.ecr.us-east-1.amazonaws.com/${service}-service:latest
  docker push ${AWS_ACCOUNT_ID}.dkr.ecr.us-east-1.amazonaws.com/${service}-service:latest
done
```

### 3. Configure Terraform

```bash
cd terraform

# Update terraform.tf with your S3 bucket name
# Update environments/dev/terraform.tfvars with your ECR image URLs

# Set database password
export TF_VAR_db_password=$(openssl rand -base64 32)
```

### 4. Deploy

```bash
# Initialize
terraform init

# Create workspace
terraform workspace new dev

# Deploy
terraform apply -var-file=environments/dev/terraform.tfvars -auto-approve
```

### 5. Deploy Frontend

```bash
cd ../ecommerce-frontend

# Get outputs
export ALB_DNS=$(cd ../terraform && terraform output -raw alb_dns_name)
export FRONTEND_BUCKET=$(cd ../terraform && terraform output -raw frontend_bucket_name)
export DISTRIBUTION_ID=$(cd ../terraform && terraform output -raw cloudfront_distribution_id)

# Build and deploy
echo "REACT_APP_API_URL=http://${ALB_DNS}" > .env.production
npm install
npm run build
aws s3 sync build/ s3://${FRONTEND_BUCKET}/ --delete
aws cloudfront create-invalidation --distribution-id $DISTRIBUTION_ID --paths "/*"
```

## Quick Commands

### View Status

```bash
# List services
aws ecs list-services --cluster ecommerce-microservices-dev

# View logs
aws logs tail /ecs/product-service-dev --follow

# Check outputs
terraform output
```

### Test APIs

```bash
export ALB_DNS=$(terraform output -raw alb_dns_name)

curl http://${ALB_DNS}/api/products
curl http://${ALB_DNS}/api/orders
curl http://${ALB_DNS}/api/inventory/1
```

### Update Services

```bash
# Rebuild and push new images
make build-all
# ... push to ECR ...

# Update infrastructure
terraform apply -var-file=environments/dev/terraform.tfvars
```

### Cleanup

```bash
terraform destroy -var-file=environments/dev/terraform.tfvars -auto-approve
```

## Common Issues

| Issue | Solution |
|-------|----------|
| Tasks not starting | Check CloudWatch Logs: `aws logs tail /ecs/product-service-dev` |
| Database connection failed | Verify security groups allow traffic from ECS tasks |
| Image not found | Verify ECR image URL in terraform.tfvars |
| High costs | Stop unused services, reduce instance sizes |

## Resource Costs (Approximate)

### Development Environment
- **ECS Fargate**: ~$50/month (5 services, 1 task each)
- **RDS**: ~$30/month (4 x db.t3.micro)
- **MSK**: ~$150/month (3 x kafka.t3.small)
- **ALB**: ~$20/month
- **NAT Gateway**: ~$100/month (3 AZs)
- **CloudWatch**: ~$10/month
- **Total**: ~$360/month

### Cost Optimization Tips
1. Use single NAT Gateway instead of 3
2. Use smaller Kafka brokers (or local Kafka for dev)
3. Stop services when not in use
4. Use Fargate Spot for non-critical services

## Next Steps

1. Configure SNS email notifications
2. Set up custom domain with Route 53
3. Add SSL certificate to ALB
4. Configure CI/CD pipeline
5. Enable enhanced monitoring

For detailed information, see:
- [README.md](README.md) - Full documentation
- [AWS_DEPLOYMENT_GUIDE.md](../AWS_DEPLOYMENT_GUIDE.md) - Step-by-step guide
- [Terraform Modules](modules/) - Module documentation
