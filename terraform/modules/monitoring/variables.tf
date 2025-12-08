variable "environment" {
  description = "Environment name"
  type        = string
}

variable "ecs_cluster_name" {
  description = "Name of the ECS cluster"
  type        = string
}

variable "product_service_name" {
  description = "Name of Product Service"
  type        = string
}

variable "order_service_name" {
  description = "Name of Order Service"
  type        = string
}

variable "inventory_service_name" {
  description = "Name of Inventory Service"
  type        = string
}

variable "payment_service_name" {
  description = "Name of Payment Service"
  type        = string
}

variable "notification_service_name" {
  description = "Name of Notification Service"
  type        = string
}

variable "alb_arn_suffix" {
  description = "ARN suffix of the ALB"
  type        = string
}

variable "product_db_identifier" {
  description = "Identifier of Product database"
  type        = string
}

variable "order_db_identifier" {
  description = "Identifier of Order database"
  type        = string
}

variable "inventory_db_identifier" {
  description = "Identifier of Inventory database"
  type        = string
}

variable "payment_db_identifier" {
  description = "Identifier of Payment database"
  type        = string
}

variable "kafka_cluster_name" {
  description = "Name of the Kafka cluster"
  type        = string
}

variable "common_tags" {
  description = "Common tags for all resources"
  type        = map(string)
}
