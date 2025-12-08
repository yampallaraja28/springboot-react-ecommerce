output "cluster_id" {
  description = "ID of the ECS cluster"
  value       = aws_ecs_cluster.main.id
}

output "cluster_name" {
  description = "Name of the ECS cluster"
  value       = aws_ecs_cluster.main.name
}

output "product_service_name" {
  description = "Name of Product Service"
  value       = aws_ecs_service.product.name
}

output "order_service_name" {
  description = "Name of Order Service"
  value       = aws_ecs_service.order.name
}

output "inventory_service_name" {
  description = "Name of Inventory Service"
  value       = aws_ecs_service.inventory.name
}

output "payment_service_name" {
  description = "Name of Payment Service"
  value       = aws_ecs_service.payment.name
}

output "notification_service_name" {
  description = "Name of Notification Service"
  value       = aws_ecs_service.notification.name
}

output "ecs_security_group_id" {
  description = "Security group ID for ECS tasks"
  value       = aws_security_group.ecs_tasks.id
}
