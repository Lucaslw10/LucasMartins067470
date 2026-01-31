#!/bin/bash

# Deploy script for Music API
# This script handles deployment to different environments

set -e

ENVIRONMENT=${1:-staging}
BRANCH=${2:-develop}
VERSION=${3:-latest}

echo "🚀 Starting deployment to $ENVIRONMENT..."
echo "   Branch: $BRANCH"
echo "   Version: $VERSION"

case $ENVIRONMENT in
  staging)
    echo "📦 Deploying to STAGING environment..."
    # Staging deployment configuration
    HOST=${STAGING_HOST:-staging.musicapi.local}
    PORT=${STAGING_PORT:-8080}
    USER=${STAGING_USER:-deploy}
    
    echo "   Target: $HOST:$PORT"
    echo "   User: $USER"
    
    # SSH deploy command
    ssh -i ~/.ssh/id_rsa "$USER@$HOST" << EOF
      cd /opt/music-api/staging
      docker-compose pull api
      docker-compose up -d api
      sleep 5
      curl -f http://localhost:$PORT/actuator/health || exit 1
      echo "✅ Staging deployment successful"
EOF
    ;;
    
  production)
    echo "📦 Deploying to PRODUCTION environment..."
    
    # Production deployment configuration
    HOST=${PROD_HOST:-prod.musicapi.local}
    PORT=${PROD_PORT:-8080}
    USER=${PROD_USER:-deploy}
    
    echo "   Target: $HOST:$PORT"
    echo "   User: $USER"
    
    # Require confirmation for production
    read -p "⚠️  Are you sure you want to deploy to PRODUCTION? (yes/no) " -n 3 -r
    echo
    if [[ ! $REPLY =~ ^[Yy][Ee][Ss]$ ]]; then
      echo "❌ Production deployment cancelled"
      exit 1
    fi
    
    # SSH deploy command with backup
    ssh -i ~/.ssh/id_rsa "$USER@$HOST" << EOF
      cd /opt/music-api/production
      
      # Create backup
      docker-compose exec -T api tar czf /tmp/backup-$(date +%Y%m%d-%H%M%S).tar.gz /data
      
      # Deploy
      docker-compose pull api
      docker-compose up -d api
      sleep 10
      
      # Health check
      curl -f http://localhost:$PORT/actuator/health || exit 1
      
      echo "✅ Production deployment successful"
EOF
    ;;
    
  local)
    echo "📦 Deploying to LOCAL environment..."
    docker-compose down
    docker-compose up -d
    sleep 5
    curl -f http://localhost:8080/actuator/health || exit 1
    echo "✅ Local deployment successful"
    ;;
    
  *)
    echo "❌ Unknown environment: $ENVIRONMENT"
    echo "Usage: $0 {staging|production|local} [branch] [version]"
    exit 1
    ;;
esac

echo ""
echo "✨ Deployment completed successfully!"
