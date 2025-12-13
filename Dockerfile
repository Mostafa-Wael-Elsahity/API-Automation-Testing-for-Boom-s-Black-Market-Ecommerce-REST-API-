# Use an official Maven image with OpenJDK 11 as the base image
FROM maven:3.8.6-openjdk-11

# Set the working directory inside the container
WORKDIR /app

# Copy the pom.xml file first to leverage Docker cache for dependencies
COPY pom.xml .

# Download dependencies (this layer will be cached if pom.xml doesn't change)
# We use 'go-offline' to download most dependencies
RUN mvn dependency:go-offline

# Copy the rest of the project source code
COPY src ./src
COPY testng.xml .

# Define the command to run the tests
# We use 'mvn test' as the default command
CMD ["mvn", "clean", "test"]
