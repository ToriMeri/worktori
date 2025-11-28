#!/bin/sh

# Wait for MinIO to be ready
until mc alias set myminio http://minio:9000 minioadmin minioadmin; do
  echo 'Waiting for MinIO...'
  sleep 2
done

# Create bucket if it doesn't exist
if mc ls myminio | grep -q "course-attachments"; then
  echo "Bucket 'course-attachments' already exists"
else
  mc mb myminio/course-attachments
  echo "Bucket 'course-attachments' created successfully"
fi

# Set bucket policy to public download (adjust as needed for security)
mc anonymous set download myminio/course-attachments

echo "MinIO initialization completed"