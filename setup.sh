# ...existing code...

# Build the Docker image with a tag and Dockerfile
docker build -t my_image_name:my_image_tag -f /path/to/Dockerfile .

# Save the Docker image to a tar file
docker save -o jugakeycloak.tar jugakeycloak:latest

# Export the Docker container to a tar file
docker export -o my_container.tar my_container_name

# ...existing code...
