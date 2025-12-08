output "vpc_id" {
  description = "ID of the VPC"
  value       = module.networking.vpc_id
}

output "alb_dns_name" {
  description = "DNS name of the Application Load Balancer"
  value       = module.load_balancer.alb_dns_name
}

output "alb_zone_id" {
  description = "Zone ID of the Application Load Balancer"
  value       = module.load_balancer.alb_zone_id
}

output "product_db_endpoint" {
  description = "Endpoint of Product Service database"
  value       = module.rds.product_db_endpoint
  sensitive   = true
}

output "order_db_endpoint" {
  description = "Endpoint of Order Service database"
  value       = module.rds.order_db_endpoint
  sensitive   = true
}

output "inventory_db_endpoint" {
  description = "Endpoint of Inventory Service database"
  value       = module.rds.inventory_db_endpoint
  sensitive   = true
}

output "payment_db_endpoint" {
  description = "Endpoint of Payment Service database"
  value       = module.rds.payment_db_endpoint
  sensitive   = true
}

output "kafka_bootstrap_brokers" {
  description = "Kafka bootstrap brokers"
  value       = module.msk.bootstrap_brokers
  sensitive   = true
}

output "cloudfront_distribution_id" {
  description = "CloudFront distribution ID for frontend"
  value       = module.s3_cloudfront.cloudfront_distribution_id
}

output "cloudfront_domain_name" {
  description = "CloudFront domain name for frontend"
  value       = module.s3_cloudfront.cloudfront_domain_name
}

output "frontend_bucket_name" {
  description = "S3 bucket name for frontend assets"
  value       = module.s3_cloudfront.frontend_bucket_name
}
