# SNS Topic for Alarms
resource "aws_sns_topic" "alarms" {
  name = "ecommerce-alarms-${var.environment}"

  tags = merge(
    var.common_tags,
    {
      Name = "Ecommerce Alarms"
    }
  )
}

# SNS Topic Subscription (email placeholder)
resource "aws_sns_topic_subscription" "alarms_email" {
  topic_arn = aws_sns_topic.alarms.arn
  protocol  = "email"
  endpoint  = "devops@example.com" # Replace with actual email
}

# CloudWatch Dashboard
resource "aws_cloudwatch_dashboard" "main" {
  dashboard_name = "ecommerce-${var.environment}"

  dashboard_body = jsonencode({
    widgets = [
      {
        type = "metric"
        properties = {
          metrics = [
            ["AWS/ECS", "CPUUtilization", "ServiceName", var.product_service_name, "ClusterName", var.ecs_cluster_name],
            [".", ".", ".", var.order_service_name, ".", "."],
            [".", ".", ".", var.inventory_service_name, ".", "."],
            [".", ".", ".", var.payment_service_name, ".", "."],
            [".", ".", ".", var.notification_service_name, ".", "."]
          ]
          period = 300
          stat   = "Average"
          region = data.aws_region.current.name
          title  = "ECS Service CPU Utilization"
        }
      },
      {
        type = "metric"
        properties = {
          metrics = [
            ["AWS/ECS", "MemoryUtilization", "ServiceName", var.product_service_name, "ClusterName", var.ecs_cluster_name],
            [".", ".", ".", var.order_service_name, ".", "."],
            [".", ".", ".", var.inventory_service_name, ".", "."],
            [".", ".", ".", var.payment_service_name, ".", "."],
            [".", ".", ".", var.notification_service_name, ".", "."]
          ]
          period = 300
          stat   = "Average"
          region = data.aws_region.current.name
          title  = "ECS Service Memory Utilization"
        }
      },
      {
        type = "metric"
        properties = {
          metrics = [
            ["AWS/ApplicationELB", "TargetResponseTime", "LoadBalancer", var.alb_arn_suffix]
          ]
          period = 300
          stat   = "Average"
          region = data.aws_region.current.name
          title  = "ALB Response Time"
        }
      },
      {
        type = "metric"
        properties = {
          metrics = [
            ["AWS/ApplicationELB", "RequestCount", "LoadBalancer", var.alb_arn_suffix]
          ]
          period = 300
          stat   = "Sum"
          region = data.aws_region.current.name
          title  = "ALB Request Count"
        }
      },
      {
        type = "metric"
        properties = {
          metrics = [
            ["AWS/RDS", "CPUUtilization", "DBInstanceIdentifier", var.product_db_identifier],
            [".", ".", ".", var.order_db_identifier],
            [".", ".", ".", var.inventory_db_identifier],
            [".", ".", ".", var.payment_db_identifier]
          ]
          period = 300
          stat   = "Average"
          region = data.aws_region.current.name
          title  = "RDS CPU Utilization"
        }
      },
      {
        type = "metric"
        properties = {
          metrics = [
            ["AWS/Kafka", "CpuUser", "Cluster Name", var.kafka_cluster_name]
          ]
          period = 300
          stat   = "Average"
          region = data.aws_region.current.name
          title  = "Kafka CPU Utilization"
        }
      }
    ]
  })
}

data "aws_region" "current" {}

# CloudWatch Alarms for ECS Services

# Product Service CPU Alarm
resource "aws_cloudwatch_metric_alarm" "product_service_cpu" {
  alarm_name          = "ecommerce-product-service-cpu-${var.environment}"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 2
  metric_name         = "CPUUtilization"
  namespace           = "AWS/ECS"
  period              = 300
  statistic           = "Average"
  threshold           = 80
  alarm_description   = "Product Service CPU utilization is too high"
  alarm_actions       = [aws_sns_topic.alarms.arn]

  dimensions = {
    ClusterName = var.ecs_cluster_name
    ServiceName = var.product_service_name
  }

  tags = var.common_tags
}

# Product Service Memory Alarm
resource "aws_cloudwatch_metric_alarm" "product_service_memory" {
  alarm_name          = "ecommerce-product-service-memory-${var.environment}"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 2
  metric_name         = "MemoryUtilization"
  namespace           = "AWS/ECS"
  period              = 300
  statistic           = "Average"
  threshold           = 80
  alarm_description   = "Product Service memory utilization is too high"
  alarm_actions       = [aws_sns_topic.alarms.arn]

  dimensions = {
    ClusterName = var.ecs_cluster_name
    ServiceName = var.product_service_name
  }

  tags = var.common_tags
}

# Order Service CPU Alarm
resource "aws_cloudwatch_metric_alarm" "order_service_cpu" {
  alarm_name          = "ecommerce-order-service-cpu-${var.environment}"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 2
  metric_name         = "CPUUtilization"
  namespace           = "AWS/ECS"
  period              = 300
  statistic           = "Average"
  threshold           = 80
  alarm_description   = "Order Service CPU utilization is too high"
  alarm_actions       = [aws_sns_topic.alarms.arn]

  dimensions = {
    ClusterName = var.ecs_cluster_name
    ServiceName = var.order_service_name
  }

  tags = var.common_tags
}

# Order Service Memory Alarm
resource "aws_cloudwatch_metric_alarm" "order_service_memory" {
  alarm_name          = "ecommerce-order-service-memory-${var.environment}"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 2
  metric_name         = "MemoryUtilization"
  namespace           = "AWS/ECS"
  period              = 300
  statistic           = "Average"
  threshold           = 80
  alarm_description   = "Order Service memory utilization is too high"
  alarm_actions       = [aws_sns_topic.alarms.arn]

  dimensions = {
    ClusterName = var.ecs_cluster_name
    ServiceName = var.order_service_name
  }

  tags = var.common_tags
}

# Inventory Service CPU Alarm
resource "aws_cloudwatch_metric_alarm" "inventory_service_cpu" {
  alarm_name          = "ecommerce-inventory-service-cpu-${var.environment}"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 2
  metric_name         = "CPUUtilization"
  namespace           = "AWS/ECS"
  period              = 300
  statistic           = "Average"
  threshold           = 80
  alarm_description   = "Inventory Service CPU utilization is too high"
  alarm_actions       = [aws_sns_topic.alarms.arn]

  dimensions = {
    ClusterName = var.ecs_cluster_name
    ServiceName = var.inventory_service_name
  }

  tags = var.common_tags
}

# Inventory Service Memory Alarm
resource "aws_cloudwatch_metric_alarm" "inventory_service_memory" {
  alarm_name          = "ecommerce-inventory-service-memory-${var.environment}"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 2
  metric_name         = "MemoryUtilization"
  namespace           = "AWS/ECS"
  period              = 300
  statistic           = "Average"
  threshold           = 80
  alarm_description   = "Inventory Service memory utilization is too high"
  alarm_actions       = [aws_sns_topic.alarms.arn]

  dimensions = {
    ClusterName = var.ecs_cluster_name
    ServiceName = var.inventory_service_name
  }

  tags = var.common_tags
}

# Payment Service CPU Alarm
resource "aws_cloudwatch_metric_alarm" "payment_service_cpu" {
  alarm_name          = "ecommerce-payment-service-cpu-${var.environment}"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 2
  metric_name         = "CPUUtilization"
  namespace           = "AWS/ECS"
  period              = 300
  statistic           = "Average"
  threshold           = 80
  alarm_description   = "Payment Service CPU utilization is too high"
  alarm_actions       = [aws_sns_topic.alarms.arn]

  dimensions = {
    ClusterName = var.ecs_cluster_name
    ServiceName = var.payment_service_name
  }

  tags = var.common_tags
}

# Payment Service Memory Alarm
resource "aws_cloudwatch_metric_alarm" "payment_service_memory" {
  alarm_name          = "ecommerce-payment-service-memory-${var.environment}"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 2
  metric_name         = "MemoryUtilization"
  namespace           = "AWS/ECS"
  period              = 300
  statistic           = "Average"
  threshold           = 80
  alarm_description   = "Payment Service memory utilization is too high"
  alarm_actions       = [aws_sns_topic.alarms.arn]

  dimensions = {
    ClusterName = var.ecs_cluster_name
    ServiceName = var.payment_service_name
  }

  tags = var.common_tags
}

# ALB Target Response Time Alarm
resource "aws_cloudwatch_metric_alarm" "alb_response_time" {
  alarm_name          = "ecommerce-alb-response-time-${var.environment}"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 2
  metric_name         = "TargetResponseTime"
  namespace           = "AWS/ApplicationELB"
  period              = 300
  statistic           = "Average"
  threshold           = 1.0
  alarm_description   = "ALB response time is too high"
  alarm_actions       = [aws_sns_topic.alarms.arn]

  dimensions = {
    LoadBalancer = var.alb_arn_suffix
  }

  tags = var.common_tags
}

# ALB 5XX Error Alarm
resource "aws_cloudwatch_metric_alarm" "alb_5xx_errors" {
  alarm_name          = "ecommerce-alb-5xx-errors-${var.environment}"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 1
  metric_name         = "HTTPCode_Target_5XX_Count"
  namespace           = "AWS/ApplicationELB"
  period              = 300
  statistic           = "Sum"
  threshold           = 10
  alarm_description   = "ALB is receiving too many 5XX errors"
  alarm_actions       = [aws_sns_topic.alarms.arn]

  dimensions = {
    LoadBalancer = var.alb_arn_suffix
  }

  tags = var.common_tags
}

# RDS CPU Alarms
resource "aws_cloudwatch_metric_alarm" "product_db_cpu" {
  alarm_name          = "ecommerce-product-db-cpu-${var.environment}"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 2
  metric_name         = "CPUUtilization"
  namespace           = "AWS/RDS"
  period              = 300
  statistic           = "Average"
  threshold           = 80
  alarm_description   = "Product database CPU utilization is too high"
  alarm_actions       = [aws_sns_topic.alarms.arn]

  dimensions = {
    DBInstanceIdentifier = var.product_db_identifier
  }

  tags = var.common_tags
}

resource "aws_cloudwatch_metric_alarm" "order_db_cpu" {
  alarm_name          = "ecommerce-order-db-cpu-${var.environment}"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 2
  metric_name         = "CPUUtilization"
  namespace           = "AWS/RDS"
  period              = 300
  statistic           = "Average"
  threshold           = 80
  alarm_description   = "Order database CPU utilization is too high"
  alarm_actions       = [aws_sns_topic.alarms.arn]

  dimensions = {
    DBInstanceIdentifier = var.order_db_identifier
  }

  tags = var.common_tags
}

resource "aws_cloudwatch_metric_alarm" "inventory_db_cpu" {
  alarm_name          = "ecommerce-inventory-db-cpu-${var.environment}"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 2
  metric_name         = "CPUUtilization"
  namespace           = "AWS/RDS"
  period              = 300
  statistic           = "Average"
  threshold           = 80
  alarm_description   = "Inventory database CPU utilization is too high"
  alarm_actions       = [aws_sns_topic.alarms.arn]

  dimensions = {
    DBInstanceIdentifier = var.inventory_db_identifier
  }

  tags = var.common_tags
}

resource "aws_cloudwatch_metric_alarm" "payment_db_cpu" {
  alarm_name          = "ecommerce-payment-db-cpu-${var.environment}"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 2
  metric_name         = "CPUUtilization"
  namespace           = "AWS/RDS"
  period              = 300
  statistic           = "Average"
  threshold           = 80
  alarm_description   = "Payment database CPU utilization is too high"
  alarm_actions       = [aws_sns_topic.alarms.arn]

  dimensions = {
    DBInstanceIdentifier = var.payment_db_identifier
  }

  tags = var.common_tags
}

# X-Ray Sampling Rule
resource "aws_xray_sampling_rule" "main" {
  rule_name      = "ecommerce-${var.environment}"
  priority       = 1000
  version        = 1
  reservoir_size = 1
  fixed_rate     = 0.05
  url_path       = "*"
  host           = "*"
  http_method    = "*"
  service_type   = "*"
  service_name   = "*"
  resource_arn   = "*"

  attributes = {
    Environment = var.environment
  }
}

# X-Ray Group
resource "aws_xray_group" "main" {
  group_name        = "ecommerce-${var.environment}"
  filter_expression = "service(\"product-service\") OR service(\"order-service\") OR service(\"inventory-service\") OR service(\"payment-service\")"

  insights_configuration {
    insights_enabled      = true
    notifications_enabled = false
  }

  tags = var.common_tags
}
