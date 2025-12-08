output "alb_arn" {
  description = "ARN of the Application Load Balancer"
  value       = aws_lb.main.arn
}

output "alb_arn_suffix" {
  description = "ARN suffix of the ALB for CloudWatch metrics"
  value       = aws_lb.main.arn_suffix
}

output "alb_dns_name" {
  description = "DNS name of the Application Load Balancer"
  value       = aws_lb.main.dns_name
}

output "alb_zone_id" {
  description = "Zone ID of the Application Load Balancer"
  value       = aws_lb.main.zone_id
}

output "target_group_product_arn" {
  description = "ARN of Product Service target group"
  value       = aws_lb_target_group.product.arn
}

output "target_group_order_arn" {
  description = "ARN of Order Service target group"
  value       = aws_lb_target_group.order.arn
}

output "target_group_inventory_arn" {
  description = "ARN of Inventory Service target group"
  value       = aws_lb_target_group.inventory.arn
}

output "target_group_payment_arn" {
  description = "ARN of Payment Service target group"
  value       = aws_lb_target_group.payment.arn
}

output "alb_security_group_id" {
  description = "Security group ID for ALB"
  value       = aws_security_group.alb.id
}
