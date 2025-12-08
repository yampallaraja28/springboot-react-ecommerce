variable "environment" {
  description = "Environment name"
  type        = string
}

variable "vpc_id" {
  description = "VPC ID"
  type        = string
}

variable "private_subnet_ids" {
  description = "List of private subnet IDs"
  type        = list(string)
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

variable "product_db_endpoint" {
  description = "Product database endpoint"
  type        = string
}

variable "order_db_endpoint" {
  description = "Order database endpoint"
  type        = string
}

variable "inventory_db_endpoint" {
  description = "Inventory database endpoint"
  type        = string
}

variable "payment_db_endpoint" {
  description = "Payment database endpoint"
  type        = string
}

variable "db_password" {
  description = "Database password"
  type        = string
  sensitive   = true
}

variable "kafka_bootstrap_brokers" {
  description = "Kafka bootstrap brokers"
  type        = string
}

variable "alb_target_group_product_arn" {
  description = "ARN of Product Service target group"
  type        = string
}

variable "alb_target_group_order_arn" {
  description = "ARN of Order Service target group"
  type        = string
}

variable "alb_target_group_inventory_arn" {
  description = "ARN of Inventory Service target group"
  type        = string
}

variable "alb_target_group_payment_arn" {
  description = "ARN of Payment Service target group"
  type        = string
}

variable "common_tags" {
  description = "Common tags for all resources"
  type        = map(string)
}
