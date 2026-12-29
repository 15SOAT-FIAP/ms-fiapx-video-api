#!/bin/bash
set -euo pipefail

BUCKET=fiapx-videos

awslocal s3api create-bucket --bucket "$BUCKET"

awslocal s3api put-bucket-cors \
  --bucket "$BUCKET" \
  --cors-configuration '{"CORSRules":[{"AllowedOrigins":["http://localhost:5173"],"AllowedMethods":["PUT"],"AllowedHeaders":["*"]}]}'
