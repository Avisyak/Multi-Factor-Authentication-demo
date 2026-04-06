#!/bin/bash

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${BLUE}╔════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║   MFA Demo - Quick Start                  ║${NC}"
echo -e "${BLUE}╔════════════════════════════════════════════╗${NC}"
echo ""

# Check Java
echo -e "${YELLOW}[1/4]${NC} Checking Java installation..."
if ! command -v java &> /dev/null; then
    echo -e "${RED}❌ Java not found. Please install Java 17+${NC}"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo -e "${RED}❌ Java 17+ required. Current: $JAVA_VERSION${NC}"
    exit 1
fi

echo -e "${GREEN}✓ Java $JAVA_VERSION found${NC}"
echo ""

# Check Docker
echo -e "${YELLOW}[2/4]${NC} Checking Docker..."
if command -v docker &> /dev/null && command -v docker-compose &> /dev/null; then
    echo -e "${GREEN}✓ Docker found${NC}"
    
    echo -e "${YELLOW}Starting PostgreSQL container...${NC}"
    docker-compose up -d postgres
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ PostgreSQL started${NC}"
        sleep 3
        DB_MODE="PostgreSQL"
    else
        echo -e "${RED}❌ Failed to start PostgreSQL${NC}"
        echo -e "${YELLOW}⚠ Falling back to H2 in-memory database${NC}"
        PROFILE="-Dspring-boot.run.profiles=dev"
        DB_MODE="H2 (in-memory)"
    fi
else
    echo -e "${YELLOW}⚠ Docker not found${NC}"
    echo -e "${YELLOW}⚠ Using H2 in-memory database${NC}"
    PROFILE="-Dspring-boot.run.profiles=dev"
    DB_MODE="H2 (in-memory)"
fi
echo ""

# Build
echo -e "${YELLOW}[3/4]${NC} Building application..."
./mvnw clean package -DskipTests

if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Build failed${NC}"
    exit 1
fi

echo -e "${GREEN}✓ Build successful${NC}"
echo ""

# Run
echo -e "${YELLOW}[4/4]${NC} Starting application..."
echo -e "${BLUE}════════════════════════════════════════════${NC}"
echo -e "  ${GREEN}Database:${NC} $DB_MODE"
echo -e "  ${GREEN}Server:${NC} http://localhost:8080"
echo -e "  ${GREEN}Admin:${NC} admin / Admin@12345"
echo -e "${BLUE}════════════════════════════════════════════${NC}"
echo ""
echo -e "${YELLOW}Press Ctrl+C to stop${NC}"
echo ""

./mvnw spring-boot:run $PROFILE
