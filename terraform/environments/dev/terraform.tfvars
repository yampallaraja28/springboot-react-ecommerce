# Development Environment Configuration

environment = "dev"
aws_region  = "us-east-1"

# VPC Configuration
vpc_cidr           = "10.0.0.0/16"
availability_zones = ["us-east-1a", "us-east-1b", "us-east-1c"]

# Database Configuration
# db_password should be set via environment variable: TF_VAR_db_password
enable_multi_az            = false
enable_deletion_protection = false

# Docker Images (update with your ECR repository URLs)
product_service_image      = "product-service:latest"
order_service_image        = "order-service:latest"
inventory_service_image    = "inventory-service:latest"
payment_service_image      = "payment-service:latest"
notification_service_image = "notification-service:latest"
