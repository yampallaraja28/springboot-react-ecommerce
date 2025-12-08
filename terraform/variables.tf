variable "aws_region" {
  description = "AWS region for resources"
  type        = string
  default     = "us-east-1"
}

variable "environment" {
  description = "Environment name (dev, staging, prod)"
  type        = string
  validation {
    condition     = contains(["dev", "staging", "prod"], var.environment)
    error_message = "Environment must be dev, staging, or prod."
  }
}

variable "vpc_cidr" {
  description = "CIDR block for VPC"
  type        = string
  default     = "10.0.0.0/16"
}

variable "availability_zones" {
  description = "List of availability zones"
  type        = list(string)
  default     = ["us-east-1a", "us-east-1b", "us-east-1c"]
}

variable "db_password" {
  description = "Master password for RDS instances"
  type        = string
  sensitive   = true
}

variable "product_service_image" {
  description = "Docker image for Product Service"
  type        = string
}

variable "order_service_image" {
  description = "Docker image for Order Service"
  type        = string
}

variable "inventory_service_image" {
  description = "Docker image for Inventory Service"
  type        = string
}

variable "payment_service_image" {
  description = "Docker image for Payment Service"
  type        = string
}

variable "notification_service_image" {
  description = "Docker image for Notification Service"
  type        = string
}

variable "enable_deletion_protection" {
  description = "Enable deletion protection for production resources"
  type        = bool
  default     = false
}

variable "enable_multi_az" {
  description = "Enable Multi-AZ deployment for RDS"
  type        = bool
  default     = false
}
