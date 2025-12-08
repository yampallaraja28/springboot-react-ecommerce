output "sns_topic_arn" {
  description = "ARN of the SNS topic for alarms"
  value       = aws_sns_topic.alarms.arn
}

output "dashboard_name" {
  description = "Name of the CloudWatch dashboard"
  value       = aws_cloudwatch_dashboard.main.dashboard_name
}

output "xray_group_name" {
  description = "Name of the X-Ray group"
  value       = aws_xray_group.main.group_name
}

output "xray_group_arn" {
  description = "ARN of the X-Ray group"
  value       = aws_xray_group.main.arn
}
