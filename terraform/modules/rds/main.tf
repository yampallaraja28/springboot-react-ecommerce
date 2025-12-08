# DB Subnet Group
resource "aws_db_subnet_group" "main" {
  name       = "ecommerce-db-subnet-group-${var.environment}"
  subnet_ids = var.database_subnet_ids

  tags = merge(
    var.common_tags,
    {
      Name = "ecommerce-db-subnet-group-${var.environment}"
    }
  )
}

# Security Group for RDS
resource "aws_security_group" "rds" {
  name        = "ecommerce-rds-sg-${var.environment}"
  description = "Security group for RDS instances"
  vpc_id      = var.vpc_id

  ingress {
    description = "PostgreSQL from VPC"
    from_port   = 5432
    to_port     = 5432
    protocol    = "tcp"
    cidr_blocks = [data.aws_vpc.main.cidr_block]
  }

  egress {
    description = "Allow all outbound"
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = merge(
    var.common_tags,
    {
      Name = "ecommerce-rds-sg-${var.environment}"
    }
  )
}

data "aws_vpc" "main" {
  id = var.vpc_id
}

# Product Service Database
resource "aws_db_instance" "product" {
  identifier     = "ecommerce-product-db-${var.environment}"
  engine         = "postgres"
  engine_version = "14.9"
  instance_class = var.environment == "prod" ? "db.t3.small" : "db.t3.micro"
  
  allocated_storage     = var.environment == "prod" ? 100 : 20
  max_allocated_storage = var.environment == "prod" ? 200 : 50
  storage_type          = "gp3"
  storage_encrypted     = true

  db_name  = "productdb"
  username = "postgres"
  password = var.db_password
  port     = 5432

  vpc_security_group_ids = [aws_security_group.rds.id]
  db_subnet_group_name   = aws_db_subnet_group.main.name
  publicly_accessible    = false

  backup_retention_period = var.environment == "prod" ? 7 : 1
  backup_window           = "03:00-04:00"
  maintenance_window      = "mon:04:00-mon:05:00"
  
  multi_az               = var.enable_multi_az
  skip_final_snapshot    = var.environment != "prod"
  final_snapshot_identifier = var.environment == "prod" ? "ecommerce-product-db-final-${var.environment}" : null
  deletion_protection    = var.enable_deletion_protection

  enabled_cloudwatch_logs_exports = ["postgresql", "upgrade"]
  performance_insights_enabled    = var.environment == "prod"
  
  tags = merge(
    var.common_tags,
    {
      Name    = "Product Database"
      Service = "product-service"
    }
  )
}

# Order Service Database
resource "aws_db_instance" "order" {
  identifier     = "ecommerce-order-db-${var.environment}"
  engine         = "postgres"
  engine_version = "14.9"
  instance_class = var.environment == "prod" ? "db.t3.small" : "db.t3.micro"
  
  allocated_storage     = var.environment == "prod" ? 100 : 20
  max_allocated_storage = var.environment == "prod" ? 200 : 50
  storage_type          = "gp3"
  storage_encrypted     = true

  db_name  = "orderdb"
  username = "postgres"
  password = var.db_password
  port     = 5432

  vpc_security_group_ids = [aws_security_group.rds.id]
  db_subnet_group_name   = aws_db_subnet_group.main.name
  publicly_accessible    = false

  backup_retention_period = var.environment == "prod" ? 7 : 1
  backup_window           = "03:00-04:00"
  maintenance_window      = "mon:04:00-mon:05:00"
  
  multi_az               = var.enable_multi_az
  skip_final_snapshot    = var.environment != "prod"
  final_snapshot_identifier = var.environment == "prod" ? "ecommerce-order-db-final-${var.environment}" : null
  deletion_protection    = var.enable_deletion_protection

  enabled_cloudwatch_logs_exports = ["postgresql", "upgrade"]
  performance_insights_enabled    = var.environment == "prod"
  
  tags = merge(
    var.common_tags,
    {
      Name    = "Order Database"
      Service = "order-service"
    }
  )
}

# Inventory Service Database
resource "aws_db_instance" "inventory" {
  identifier     = "ecommerce-inventory-db-${var.environment}"
  engine         = "postgres"
  engine_version = "14.9"
  instance_class = var.environment == "prod" ? "db.t3.small" : "db.t3.micro"
  
  allocated_storage     = var.environment == "prod" ? 100 : 20
  max_allocated_storage = var.environment == "prod" ? 200 : 50
  storage_type          = "gp3"
  storage_encrypted     = true

  db_name  = "inventorydb"
  username = "postgres"
  password = var.db_password
  port     = 5432

  vpc_security_group_ids = [aws_security_group.rds.id]
  db_subnet_group_name   = aws_db_subnet_group.main.name
  publicly_accessible    = false

  backup_retention_period = var.environment == "prod" ? 7 : 1
  backup_window           = "03:00-04:00"
  maintenance_window      = "mon:04:00-mon:05:00"
  
  multi_az               = var.enable_multi_az
  skip_final_snapshot    = var.environment != "prod"
  final_snapshot_identifier = var.environment == "prod" ? "ecommerce-inventory-db-final-${var.environment}" : null
  deletion_protection    = var.enable_deletion_protection

  enabled_cloudwatch_logs_exports = ["postgresql", "upgrade"]
  performance_insights_enabled    = var.environment == "prod"
  
  tags = merge(
    var.common_tags,
    {
      Name    = "Inventory Database"
      Service = "inventory-service"
    }
  )
}

# Payment Service Database
resource "aws_db_instance" "payment" {
  identifier     = "ecommerce-payment-db-${var.environment}"
  engine         = "postgres"
  engine_version = "14.9"
  instance_class = var.environment == "prod" ? "db.t3.small" : "db.t3.micro"
  
  allocated_storage     = var.environment == "prod" ? 100 : 20
  max_allocated_storage = var.environment == "prod" ? 200 : 50
  storage_type          = "gp3"
  storage_encrypted     = true

  db_name  = "paymentdb"
  username = "postgres"
  password = var.db_password
  port     = 5432

  vpc_security_group_ids = [aws_security_group.rds.id]
  db_subnet_group_name   = aws_db_subnet_group.main.name
  publicly_accessible    = false

  backup_retention_period = var.environment == "prod" ? 7 : 1
  backup_window           = "03:00-04:00"
  maintenance_window      = "mon:04:00-mon:05:00"
  
  multi_az               = var.enable_multi_az
  skip_final_snapshot    = var.environment != "prod"
  final_snapshot_identifier = var.environment == "prod" ? "ecommerce-payment-db-final-${var.environment}" : null
  deletion_protection    = var.enable_deletion_protection

  enabled_cloudwatch_logs_exports = ["postgresql", "upgrade"]
  performance_insights_enabled    = var.environment == "prod"
  
  tags = merge(
    var.common_tags,
    {
      Name    = "Payment Database"
      Service = "payment-service"
    }
  )
}
