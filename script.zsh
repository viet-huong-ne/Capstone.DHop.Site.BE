#!/bin/zsh

set -e

GREEN="\033[1;32m"
YELLOW="\033[1;33m"
CYAN="\033[1;36m"
RESET="\033[0m"

echo ""
echo "${CYAN}========= FLYWAY CONFIGURATION =========${RESET}"

read -r "DB_HOST?Host (default: localhost): "
DB_HOST=${DB_HOST:-localhost}

read -r "DB_PORT?Port (default: 5432): "
DB_PORT=${DB_PORT:-5432}

read -r "DB_NAME?Database name: "
DB_NAME=${DB_NAME:-postgres}

read -r "DB_USER?User: "
DB_USER=${DB_USER:-postgres}

read -rs "DB_PASS?Password: "
echo ""

DB_URL="jdbc:postgresql://$DB_HOST:$DB_PORT/$DB_NAME"

echo "${GREEN}✔ Database URL: $DB_URL${RESET}"
echo "${GREEN}✔ User: $DB_USER${RESET}"
echo "${YELLOW}----------------------------------------${RESET}"

show_menu() {
  echo ""
  echo "${CYAN}========= SCRIPT =========${RESET}"
  echo "1) Maven clean install (skip tests)"
  echo "2) Start database (docker compose -f infra.yml up -d)"
  echo "3) Build backend Docker image"
  echo "4) Deploy (docker compose up -d)"
  echo "5) Flyway migrate"
  echo "6) Flyway clean"
  echo "7) Export .env into terminal"
  echo "0) Exit"
  echo "============================"
  echo -n "${YELLOW}Chọn option: ${RESET}"
}

while true; do
  show_menu
  read -r choice
  echo ""

  case $choice in
    1)
      echo "${GREEN}>> Maven clean install -DskipTests${RESET}"
      mvn clean install -DskipTests
      ;;
    2)
      echo "${GREEN}>> Starting database...${RESET}"
      docker compose -f infra.yml up -d
      ;;
    3)
      echo "${GREEN}>> Building Docker image...${RESET}"
      docker build .
      ;;
    4)
      echo "${GREEN}>> Deploying with docker compose...${RESET}"
      docker compose up -d
      ;;
    5)
      echo "${GREEN}>> Running Flyway migrate...${RESET}"
      mvn flyway:migrate \
        -Dflyway.url=$DB_URL \
        -Dflyway.user=$DB_USER \
        -Dflyway.password=$DB_PASS
      ;;
    6)
      echo "${GREEN}>> Running Flyway clean...${RESET}"
      mvn flyway:clean \
        -Dflyway.url=$DB_URL \
        -Dflyway.user=$DB_USER \
        -Dflyway.password=$DB_PASS
      ;;
    7)
      echo "${GREEN}>> Export .env into terminal...${RESET}"
      if [ -f .env ]; then
        set -a
        source .env
        set +a
        echo "${GREEN}✔ .env variables loaded successfully.${RESET}"
      else
        echo "${YELLOW}⚠️  .env file not found, skipping environment load.${RESET}"
      fi
      ;;
    0)
      echo "${CYAN}Bye 👋${RESET}"
      break
      ;;
    *)
      echo "${YELLOW}Lựa chọn không hợp lệ!${RESET}"
      ;;
  esac
done
