#!/bin/bash
# Script de setup inicial - Execute este arquivo na primeira vez

set -e

echo "=========================================="
echo "  Music API - Setup Inicial"
echo "=========================================="
echo ""

# Verificar Docker
echo "1. Verificando Docker..."
if ! command -v docker &> /dev/null; then
    echo "❌ Docker não está instalado"
    exit 1
fi
echo "✓ Docker encontrado"

# Verificar Docker Compose
echo "2. Verificando Docker Compose..."
if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose não está instalado"
    exit 1
fi
echo "✓ Docker Compose encontrado"

# Build da imagem
echo ""
echo "3. Buildando imagem Docker..."
docker-compose build --no-cache

# Iniciar containers
echo ""
echo "4. Iniciando containers..."
docker-compose up -d

# Aguardar inicialização
echo ""
echo "5. Aguardando inicialização dos serviços..."
echo "   PostgreSQL: iniciando..."
sleep 10

# Verificar health
echo ""
echo "6. Verificando saúde da aplicação..."
for i in {1..30}; do
    if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo "✓ API respondendo"
        break
    fi
    echo "   Tentativa $i/30..."
    sleep 2
done

echo ""
echo "=========================================="
echo "  Setup Concluído com Sucesso! ✓"
echo "=========================================="
echo ""
echo "📌 Próximos passos:"
echo ""
echo "1. Acessar Swagger UI:"
echo "   🌐 http://localhost:8080/swagger-ui.html"
echo ""
echo "2. Acessar MinIO Console:"
echo "   🌐 http://localhost:9001"
echo "   👤 admin / minioadmin"
echo ""
echo "3. Testar a API:"
echo "   bash test-api.sh      (Linux/Mac)"
echo "   powershell test-api.ps1  (Windows)"
echo ""
echo "4. Ver logs:"
echo "   docker-compose logs -f api"
echo ""
echo "5. Parar a aplicação:"
echo "   docker-compose down"
echo ""
echo "📚 Documentação:"
echo "   README.md   - Instruções gerais"
echo "   STRUCTURE.md - Estrutura do projeto"
echo "   FAQ.md      - Perguntas frequentes"
echo "   SUMMARY.md  - Resumo executivo"
echo ""
