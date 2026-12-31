FROM eclipse-temurin:17

WORKDIR /app

COPY . .

RUN mkdir -p lib

RUN wget -O lib/mysql-connector-j.jar https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/9.7.0/mysql-connector-j-9.7.0.jar

RUN javac -cp "lib/*" -d . src/com/smartlog/*.java

CMD ["java", "-cp", ".:lib/*", "com.smartlog.SmartLogDetector"]
