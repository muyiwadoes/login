# Deploy Java Application on AWS 3-Tier Architecture

![AWS Architecture](aws-architecture.png)

## Table of Contents

1. [Project Overview](#project-overview)
2. [Architecture Overview](#architecture-overview)
3. [Pre-Requisites](#pre-requisites)
4. [Infrastructure Setup](#infrastructure-setup)
   - [VPC and Networking](#vpc-and-networking)
   - [Security Configuration](#security-configuration)
   - [Database Layer](#database-layer)
5. [Application Setup](#application-setup)
   - [Build Environment](#build-environment)
   - [Application Deployment](#application-deployment)
   - [Load Balancing and Auto Scaling](#load-balancing-and-auto-scaling)
6. [Monitoring and Maintenance](#monitoring-and-maintenance)
7. [Security Best Practices](#security-best-practices)
8. [Troubleshooting Guide](#troubleshooting-guide)
9. [Contributing](#contributing)

---

![3-Tier Architecture Diagram](three-tier-architecture.jpg)

---

# Project Overview

## Introduction

This repository contains a Java-based login and registration application and Terraform configuration for an AWS three-tier infrastructure foundation.

The application uses Spring Boot 2.7.18, Java 11, JSP for its user interface, and MySQL for data storage. It provides user registration, login, and session-based access to a protected user page.

The infrastructure configuration is maintained separately under the `infrastructure/` directory. It uses Terraform to define AWS networking, security, load balancing, compute, database, and monitoring resources.

The application and infrastructure configurations are separate components. The Terraform configuration provides an infrastructure foundation; it does not currently automate the complete application build and deployment process.

For application-specific documentation, database configuration, and application security details, see [`application/README.md`](application/README.md).

### Key Features

- Java Spring Boot login and registration application.
- JSP-based user interface.
- MySQL database integration.
- BCrypt password hashing for newly registered users.
- Migration of legacy plaintext passwords to BCrypt after successful login.
- Prepared SQL statements and server-side input validation.
- Session-based access control for the user page.
- CSRF protection for POST form submissions.
- Terraform modules for AWS networking, security, load balancing, compute, database, and monitoring resources.
- CloudWatch alarms for selected RDS and Auto Scaling metrics.
- VPC Flow Logs configuration.

The infrastructure configuration is a starting point and requires further review and configuration before production use.

## Architecture Overview

### Infrastructure Components

The infrastructure is organised into three logical tiers:

1. **Network Tier**
   - A dedicated Amazon VPC.
   - Public and private subnets.
   - Internet Gateway.
   - NAT Gateways and route tables.
   - VPC Flow Logs.

2. **Application Tier**
   - Application Load Balancer.
   - EC2 launch template.
   - Auto Scaling Group.
   - Instance bootstrap configuration for Java 11 and Apache Tomcat.

   The current EC2 user data installs the Java runtime and Tomcat. It does not retrieve or deploy the application WAR file.

3. **Database Tier**
   - Amazon RDS for MySQL 8.0.
   - Encrypted database storage.
   - Automated backup retention configuration.
   - Database configuration for the application.

4. **Monitoring**
   - CloudWatch log group.
   - CloudWatch alarms for selected RDS metrics.
   - CloudWatch alarm for EC2 Auto Scaling Group CPU utilisation.
   - VPC Flow Logs.

The current configuration does not establish a complete CI/CD pipeline, automated WAR deployment, Multi-AZ database deployment, or monitoring notification workflow.

### Network Architecture

The Terraform configuration defines a single VPC with public and private subnet groups.

- Public subnets provide the network placement for internet-facing resources.
- An Internet Gateway provides internet connectivity for public subnets.
- NAT Gateways provide outbound internet access for resources in private subnets.
- Private subnets are intended for application and database resources.
- Route tables control traffic between the subnet groups and their respective gateways.
- VPC Flow Logs are configured for network traffic logging.

The current configuration uses an Application Load Balancer with an HTTP listener on port 80. HTTPS termination is not configured.

The default subnet configuration uses two public and two private subnets. The subnet counts and availability-zone placement should be reviewed together because the NAT and private route configuration assumes corresponding public and private subnet entries.

---

# Pre-Requisites

## Required Accounts and Tools

### 1. AWS Account Setup

An AWS account is required to provision the infrastructure defined in the Terraform configuration.

Before using the infrastructure configuration:

- Create or use an AWS account.
- Configure an IAM identity with the permissions required for the resources being managed.
- Apply least-privilege access policies.
- Select the AWS region in which the resources will be provisioned.
- Review regional resource availability and pricing.

AWS account documentation: https://aws.amazon.com/

Do not commit AWS access keys, secret keys, passwords, or other credentials to the repository.

### 2. Development Tools

The following tools are relevant to the application and infrastructure configuration:

- **Git:** Source control.
- **Terraform:** Infrastructure as Code. The configuration requires Terraform 1.0 or later.
- **AWS Provider:** The Terraform configuration uses AWS provider version constraint `~> 4.0`.
- **Java:** Java 11.
- **Apache Maven:** Java application build management.
- **MySQL:** Database service used by the application.
- **AWS CLI:** Optional command-line interface for AWS resource administration.

Tool versions and regional compatibility should be checked before using the configuration.

### 3. CI/CD Integration

The repository does not currently contain a verified, complete CI/CD workflow for building, testing, scanning, publishing, and deploying the application.

The infrastructure configuration and application source code are maintained separately. A CI/CD pipeline can be introduced as a future enhancement to automate application packaging and delivery.

---

# Infrastructure Setup

## VPC and Networking

The Terraform configuration for the AWS infrastructure is located in the `infrastructure/` directory.

The networking resources are defined through reusable Terraform modules.

### 1. VPC Creation

The VPC module defines the AWS virtual network and its associated networking resources.

The configuration includes:

- VPC and CIDR configuration.
- Internet Gateway.
- Public and private subnet groups.
- Route tables and route associations.
- NAT Gateway resources.
- Elastic IP addresses for NAT Gateways.
- VPC Flow Logs.
- CloudWatch log group and IAM permissions for flow-log delivery.

Review the configured CIDR ranges and availability zones before provisioning resources.

### 2. Subnet Configuration

The VPC configuration separates public and private network resources.

Public subnets are associated with routes through the Internet Gateway. Private subnets use NAT Gateway routes for outbound internet access.

The current routing configuration assumes that the number of public and private subnets is aligned. If the subnet configuration is changed, the NAT Gateway and private route associations must also be reviewed.

### 3. Gateway Setup

Two gateway types are defined in the networking configuration:

- **Internet Gateway:** Provides internet connectivity for resources in public subnets.
- **NAT Gateway:** Provides outbound internet access for resources in private subnets without directly assigning them public IP addresses.

NAT Gateway placement, route associations, and availability-zone design should be reviewed before deployment.

## Security Configuration

### 1. Security Groups

The Terraform configuration defines security groups for the infrastructure resources.

The Application Load Balancer is configured to receive HTTP traffic on port 80. Although security-group rules include HTTPS-related configuration, an HTTPS listener and TLS certificate are not currently configured.

Before provisioning:

- Restrict inbound access to only the ports required by each resource.
- Do not expose SSH access to `0.0.0.0/0`.
- If administrative SSH access is required, restrict it to trusted source CIDR ranges.
- Review the security-group references between the ALB and application instances.
- Remove or restrict unused ingress rules.
- Configure HTTPS and a valid TLS certificate before exposing the application to production traffic.

A bastion host is not currently provisioned by this configuration.

The ALB security-group configuration should also be reviewed to ensure that the intended security-group resource is correctly passed between the root configuration and the ALB module.

### 2. IAM Roles and Policies

IAM roles and policies are defined for the AWS services that require permissions.

The networking configuration includes an IAM role and policy for VPC Flow Logs delivery to CloudWatch.

Review all IAM permissions before provisioning. Apply least-privilege policies and avoid granting broad administrative permissions where narrower permissions are sufficient.

## Database Layer

### 1. RDS Instance Creation

The database module defines an Amazon RDS for MySQL instance.

The current configuration includes:

- MySQL engine version 8.0.
- Instance class `db.t3.micro`.
- Initial allocated storage of 20 GB.
- General Purpose SSD storage using the `gp2` storage type.
- Maximum allocated storage of 100 GB.
- Storage encryption.
- Automated backup retention of 7 days.

The current RDS configuration does not enable Multi-AZ deployment. It also has deletion protection disabled and skips the final snapshot when the instance is deleted.

These lifecycle settings are suitable only for an environment where their implications are understood. Review backup retention, deletion protection, and final snapshot behaviour before using the configuration for important or production data.

### 2. Database Initialization

The application uses a MySQL database named `UserDB`.

The database contains an `Employee` table used for user registration and authentication.

The actual database schema, required columns, connection configuration, and initialization instructions are documented in [`application/README.md`](application/README.md).

Ensure that the database connection settings supplied to the application match the database endpoint, database name, username, and password configured for the environment.

Do not store production database credentials in source code or commit them to the repository.

---

# Application Setup

## Build Environment

The application source code is located in the `application/` directory.

It is a Spring Boot web application using Java 11, JSP, and MySQL.

### 1. Maven Configuration

The application uses Apache Maven for dependency management and build configuration.

The existing Maven configuration specifies:

- Spring Boot parent version `2.7.18`.
- Java version `11`.
- WAR packaging.
- Spring Boot Web.
- Spring Security.
- Spring Boot Validation.
- Apache Tomcat Jasper.
- MySQL Connector/J.
- Spring Boot Test.

The Maven configuration is maintained in `application/pom.xml`.

The existing POM is retained as part of the application configuration. Refer to [`application/README.md`](application/README.md) for further application setup details.

### 2. Build Process

The application is packaged as a WAR application.

The build process is managed through Maven and the configuration defined in `application/pom.xml`.

The application documentation contains the relevant configuration and prerequisites. Building, running, or testing the application is a separate operation from reviewing or provisioning the Terraform infrastructure.

## Application Deployment

### 1. Tomcat Configuration

The EC2 launch template user data includes installation steps for Java 11 and Apache Tomcat.

This bootstrap configuration prepares the instance with the Java runtime and Tomcat application server.

It does not currently download, copy, or deploy the application's WAR artifact. Application packaging and delivery therefore require a separate deployment process.

Tomcat installation should be reviewed for compatibility with the application's WAR packaging and runtime requirements.

### 2. Nginx Configuration

Nginx is not part of the current infrastructure configuration.

The current application traffic architecture uses an Application Load Balancer rather than an Nginx reverse proxy.

The ALB has an HTTP listener on port 80. HTTPS and TLS termination are not currently configured.

## Load Balancing and Auto Scaling

### 1. Launch Template Configuration

The EC2 launch template defines the instance configuration used by the Auto Scaling Group.

The configuration includes an AMI ID, instance settings, and user data for installing Java 11 and Apache Tomcat.

The AMI ID currently specified in the Terraform configuration is region-specific. Verify that it is valid and appropriate for the selected AWS region before provisioning.

Review the instance type, storage, IAM permissions, security groups, and bootstrap configuration before using the launch template.

### 2. Auto Scaling Group

The Auto Scaling Group module defines the EC2 instance group and its association with the application load-balancing resources.

The desired capacity, minimum capacity, and maximum capacity are controlled by the Terraform configuration.

Review these values together with the selected instance type, availability zones, health checks, and target-group configuration.

The presence of an Auto Scaling Group does not by itself establish that the application has been deployed successfully or that the environment has been validated for production availability.

---

# Monitoring and Maintenance

## CloudWatch Setup

The Terraform configuration defines CloudWatch resources for selected infrastructure metrics and logging.

### 1. Metrics Configuration

The monitoring module includes CloudWatch alarms for:

- RDS CPU utilisation.
- RDS freeable memory.
- Auto Scaling Group CPU utilisation.

These alarms provide visibility into selected infrastructure metrics.

The current alarm configuration does not define notification actions. Configure appropriate notification destinations, such as Amazon SNS, if operational alerts are required.

### 2. Log Management

The infrastructure configuration includes:

- VPC Flow Logs.
- A CloudWatch log group for VPC Flow Logs.
- A CloudWatch application log group with 14-day retention.

Although the application log group is defined, the current EC2 user data does not install or configure the CloudWatch Agent to forward application or operating-system logs.

Configure and verify log collection separately before relying on CloudWatch for application log monitoring.

---

# Security Best Practices

## 1. Network Security

- Use private subnets for application and database resources where appropriate.
- Restrict security-group ingress to required ports and trusted sources.
- Do not expose SSH access to the public internet.
- Use HTTPS with a valid TLS certificate before handling production traffic.
- Review security-group references and routing rules before provisioning.
- Apply least-privilege network access between the ALB, application instances, and database.

## 2. Application Security

- Use BCrypt for password hashing.
- Keep CSRF protection enabled for state-changing POST requests.
- Use prepared SQL statements for database operations.
- Validate user input on the server side.
- Keep authentication and session handling consistent with the application implementation.
- Do not commit database credentials, secret keys, or other sensitive configuration values.
- Replace configuration placeholders with valid environment-specific values outside source control.

The application's authentication and security implementation is described in [`application/README.md`](application/README.md).

## 3. Data Security

- Use encrypted storage for the RDS database.
- Review automated backup retention and recovery requirements.
- Enable deletion protection where appropriate.
- Review final snapshot settings before deleting database resources.
- Restrict database access to the application resources that require it.
- Use strong database credentials and manage them outside source control.
- Consider database-level unique constraints for fields such as usernames and email addresses.
- Review encryption requirements for data in transit between the application and database.

---

# Troubleshooting Guide

## Common Issues and Solutions

### 1. Connection Issues

When investigating application or infrastructure connectivity problems, review the following:

- Confirm that the VPC and subnet CIDR ranges are correct.
- Check route-table associations.
- Confirm that the Internet Gateway and NAT Gateway routes are configured as intended.
- Review security-group ingress and egress rules.
- Verify that the ALB listener and target-group configuration are correct.
- Check the health status of registered application targets.
- Confirm that the application is configured with the correct database endpoint and credentials.
- Verify that the RDS instance is available and that the application can reach its database port.
- Check that the required application and database configuration values are supplied.

Do not resolve connectivity problems by broadly opening security groups or exposing administrative ports to the internet.

### 2. Performance Issues

When investigating performance issues:

- Review the configured CloudWatch RDS CPU and freeable-memory alarms.
- Review the Auto Scaling Group CPU utilisation alarm.
- Check EC2 instance health and Auto Scaling Group activity.
- Review ALB target health and request distribution.
- Inspect database resource utilisation and connection behaviour.
- Review application logs where log collection has been configured.
- Confirm that instance sizes and database capacity are appropriate for the workload.

The current monitoring configuration covers selected infrastructure metrics. It should not be treated as a complete application observability solution.

---

# Contributing

Contributions, improvements, and documentation updates are welcome.

## How to Contribute

1. Fork the repository.
2. Create a separate branch for your changes.
3. Make the required changes.
4. Commit your work with a descriptive commit message.
5. Push the branch to your fork.
6. Open a pull request describing the changes.

Please keep contributions focused and avoid committing credentials, generated files, or unrelated changes.

## Development Setup

Clone the repository:

```bash
git clone https://github.com/muyiwadoes/login.git
cd login


# Install dependencies
mvn install

# Run tests
mvn test
```

---

## 🛠️ Author & Community

This project is maintained by **[Topnuch](https://github.com/muyiwadoes)** 💡.
Your feedback and contributions are welcome!


📧 **Connect with me:**
- **GitHub**: [@Muyiwadoes](https://github.com/muyiwadoes)
- **Repository**: (https://github.com/muyiwadoes/login)
- **Portfolio**: [Topnuch](https://personal-portfolio-topnuch.vercel.app/)
- **LinkedIn**: [Muyiwa Idowu](https://www.linkedin.com/in/muyiwa-idowu/)

---

## ⭐ Support the Project

If you found this project helpful, please consider:
- **Starring** ⭐ the repository
- **Sharing** it with your network
- **Contributing** to its improvement


> [!Important]
> This documentation is continuously evolving. For the latest updates, please check the repository regularly.
The repository is organised into two main areas:
- application/ — Spring Boot login and registration application, including its Maven configuration and application documentation.
- infrastructure/ — Terraform configuration and modules for the AWS infrastructure foundation.
Review the README files in the respective directories before making changes.

Infrastructure and application changes should be reviewed independently so that modifications to one component do not unintentionally affect the other.

