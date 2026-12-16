# Terraform State Backend Bootstrap

This directory contains the separate Terraform configuration responsible for creating the remote state resources used by the main infrastructure configuration.

## Resources

- S3 bucket for remote Terraform state.
- S3 bucket versioning.
- Server-side encryption.
- S3 public-access blocking.
- DynamoDB table for Terraform state locking.

## Bootstrap Sequence

1. Configure AWS credentials outside the repository.
2. Copy `terraform.tfvars.example` to `terraform.tfvars`.
3. Replace the account ID placeholder in the bucket name with the actual AWS account ID.
4. Initialise and apply this small s3-bucket bootstrap configuration.
5. Keep the bootstrap state file secure. It uses local state because the remote bucket does not exist before s3-bucket.
6. Configure the main infrastructure backend using `infrastructure/backend.hcl`.
7. Initialise the main infrastructure with the backend configuration and migrate any existing local state if applicable.

Do not delete the s3-bucket bootstrap state file without first securing a backup.

The s3-bucket bootstrap resources should be retained while the main infrastructure uses the remote backend.
