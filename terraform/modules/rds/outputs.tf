output "product_db_endpoint" {
  description = "Product database endpoint"
  value       = aws_db_instance.product.endpoint
}

output "product_db_identifier" {
  description = "Product database identifier"
  value       = aws_db_instance.product.identifier
}

output "order_db_endpoint" {
  description = "Order database endpoint"
  value       = aws_db_instance.order.endpoint
}

output "order_db_identifier" {
  description = "Order database identifier"
  value       = aws_db_instance.order.identifier
}

output "inventory_db_endpoint" {
  description = "Inventory database endpoint"
  value       = aws_db_instance.inventory.endpoint
}

output "inventory_db_identifier" {
  description = "Inventory database identifier"
  value       = aws_db_instance.inventory.identifier
}

output "payment_db_endpoint" {
  description = "Payment database endpoint"
  value       = aws_db_instance.payment.endpoint
}

output "payment_db_identifier" {
  description = "Payment database identifier"
  value       = aws_db_instance.payment.identifier
}

output "rds_security_group_id" {
  description = "Security group ID for RDS instances"
  value       = aws_security_group.rds.id
}
