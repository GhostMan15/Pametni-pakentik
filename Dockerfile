FROM eclipse-temurin:17-jdk

WORKDIR /app

# Install tools and Android SDK
RUN apt-get update \
    && apt-get install -y --no-install-recommends \
       wget unzip git dos2unix curl \
    && rm -rf /var/lib/apt/lists/*

# Set up Android SDK
RUN mkdir -p /opt/android-sdk && \
    cd /tmp && \
    wget -q https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip && \
    unzip -q commandlinetools-linux-11076708_latest.zip -d /opt/android-sdk && \
    rm commandlinetools-linux-11076708_latest.zip

ENV ANDROID_HOME=/opt/android-sdk
ENV PATH=${ANDROID_HOME}/cmdline-tools/bin:${ANDROID_HOME}/platform-tools:${PATH}

# Install required Android SDK components (non-interactively)
RUN yes | /opt/android-sdk/cmdline-tools/bin/sdkmanager --sdk_root=${ANDROID_HOME} \
    "platforms;android-34" \
    "build-tools;34.0.0" \
    "platform-tools"

# Copy project
COPY . /app

# Ensure Gradle wrapper is executable
RUN dos2unix gradlew && chmod +x ./gradlew

# Build debug APK
RUN ./gradlew assembleDebug --no-daemon --stacktrace

# Image doesn't run the app; it's a build container
