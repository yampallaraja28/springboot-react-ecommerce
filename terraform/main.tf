locals {
  common_tags = {
    Project     = "ecommerce-microservices"
    Environment = var.environment
    ManagedBy   = "Terraform"
  }

  is_production = var.environment == "prod"
}

# Data source for availability zones
data "aws_availability_zones" "available" {
  state = "available"
}

# Random string for unique resource naming
resource "random_string" "bucket_suffix" {
  length  = 8
  special = false
  upper   = false
}

# Networking Module
module "networking" {
  source = "./modules/networking"

  environment        = var.environment
  vpc_cidr           = var.vpc_cidr
  availability_zones = var.availability_zones
  common_tags        = local.common_tags
}

# RDS Module
module "rds" {
  source = "./modules/rds"

  environment                = var.environment
  vpc_id                     = module.networking.vpc_id
  database_subnet_ids        = module.networking.database_subnet_ids
  db_password                = var.db_password
  enable_multi_az            = var.enable_multi_az
  enable_deletion_protection = var.enable_deletion_protection
  common_tags                = local.common_tags
}

# MSK Module
module "msk" {
  source = "./modules/msk"

  environment         = var.environment
  vpc_id              = module.networking.vpc_id
  private_subnet_ids  = module.networking.private_subnet_ids
  common_tags         = local.common_tags
}

# ECS Module
module "ecs" {
  source = "./modules/ecs"

  environment                  = var.environment
  vpc_id                       = module.networking.vpc_id
  private_subnet_ids           = module.networking.private_subnet_ids
  product_service_image        = var.product_service_image
  order_service_image          = var.order_service_image
  inventory_service_image      = var.inventory_service_image
  payment_service_image        = var.payment_service_image
  notification_service_image   = var.notification_service_image
  product_db_endpoint          = module.rds.product_db_endpoint
  order_db_endpoint            = module.rds.order_db_endpoint
  inventory_db_endpoint        = module.rds.inventory_db_endpoint
  payment_db_endpoint          = module.rds.payment_db_endpoint
  db_password                  = var.db_password
  kafka_bootstrap_brokers      = module.msk.bootstrap_brokers
  alb_target_group_product_arn = module.load_balancer.target_group_product_arn
  alb_target_group_order_arn   = module.load_balancer.target_group_order_arn
  alb_target_group_inventory_arn = module.load_balancer.target_group_inventory_arn
  alb_target_group_payment_arn = module.load_balancer.target_group_payment_arn
  common_tags                  = local.common_tags
}

# Load Balancer Module
module "load_balancer" {
  source = "./modules/load-balancer"

  environment        = var.environment
  vpc_id             = module.networking.vpc_id
  public_subnet_ids  = module.networking.public_subnet_ids
  enable_deletion_protection = var.enable_deletion_protection
  common_tags        = local.common_tags
}

# S3 and CloudFront Module
module "s3_cloudfront" {
  source = "./modules/s3-cloudfront"

  environment     = var.environment
  bucket_suffix   = random_string.bucket_suffix.result
  common_tags     = local.common_tags
}

# Monitoring Module
module "monitoring" {
  source = "./modules/monitoring"

  environment                = var.environment
  ecs_cluster_name           = module.ecs.cluster_name
  product_service_name       = module.ecs.product_service_name
  order_service_name         = module.ecs.order_service_name
  inventory_service_name     = module.ecs.inventory_service_name
  payment_service_name       = module.ecs.payment_service_name
  notification_service_name  = module.ecs.notification_service_name
  alb_arn_suffix             = module.load_balancer.alb_arn_suffix
  product_db_identifier      = module.rds.product_db_identifier
  order_db_identifier        = module.rds.order_db_identifier
  inventory_db_identifier    = module.rds.inventory_db_identifier
  payment_db_identifier      = module.rds.payment_db_identifier
  kafka_cluster_name         = module.msk.cluster_name
  common_tags                = local.common_tags
}
