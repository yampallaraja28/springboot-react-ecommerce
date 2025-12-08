# Production Environment Configuration

environment = "prod"
aws_region  = "us-east-1"

# VPC Configuration
vpc_cidr           = "10.2.0.0/16"
availability_zones = ["us-east-1a", "us-east-1b", "us-east-1c"]

# Database Configuration
# db_password should be set via environment variable: TF_VAR_db_password
enable_multi_az            = true
enable_deletion_protection = true

# Docker Images (update with your ECR repository URLs)
product_service_image      = "product-service:prod"
order_service_image        = "order-service:prod"
inventory_service_image    = "inventory-service:prod"
payment_service_image      = "payment-service:prod"
notification_service_image = "notification-service:prod"
