# Smart Travel Fujian (闽韵云图)

An intelligent travel planning platform for Fujian Province, powered by AI technology. This system provides personalized travel recommendations, AI-powered itinerary planning, and an interactive travel assistant.

## 🌟 Features

- **Attraction Exploration**: Browse and search through Fujian's scenic spots with detailed information
- **AI Itinerary Planning**: Generate personalized multi-day travel plans based on user preferences
- **Intelligent Assistant**: Real-time AI chatbot for travel-related questions and recommendations
- **User Reviews**: Share and read travel experiences and reviews
- **Statistics Dashboard**: View popular destinations and travel trends

## 🏗️ Architecture

This project consists of three main components:

- **Frontend**: Vue 3 + Vite + Element Plus
- **Backend**: Spring Boot + MyBatis-Plus + LangChain4j
- **Infrastructure**: MySQL + Redis + Docker

## 🛠️ Tech Stack

### Frontend
- Vue 3 (Composition API)
- Vite
- Element Plus
- Vue Router 4
- Pinia
- Axios

### Backend
- Spring Boot 3.x
- MyBatis-Plus
- Spring Security + JWT
- LangChain4j (Alibaba Qwen AI)
- MySQL 8.0
- Redis

## 📋 Prerequisites

- Docker & Docker Compose (recommended)
- Or manually install:
  - JDK 17+
  - Node.js 16+
  - MySQL 8.0+
  - Redis 6.0+
  - Maven 3.8+

## 🚀 Quick Start

### Option 1: Docker Compose (Recommended)

1. Clone the repository
```bash
git clone <repository-url>
cd <project-directory>
```

2. Configure AI API Key
Edit `SmartTrave/src/main/resources/application.yml` and set your Alibaba DashScope API key:
```yaml
ai:
  api:
    key: sk-xxxxxxxx  # Replace with your API key
```

3. Start all services
```bash
docker-compose up -d
```

4. Access the application
- Frontend: http://localhost
- Backend API: http://localhost:8080/api

### Option 2: Manual Setup

#### Backend Setup

1. Navigate to backend directory
```bash
cd SmartTrave
```

2. Configure database and Redis in `src/main/resources/application.yml`

3. Build and run
```bash
mvn clean install
mvn spring-boot:run
```

Backend will run on http://localhost:8080

#### Frontend Setup

1. Navigate to frontend directory
```bash
cd frontend
```

2. Install dependencies
```bash
npm install
```

3. Start development server
```bash
npm run dev
```

Frontend will run on http://localhost:5173

## 📁 Project Structure

```
.
├── frontend/                 # Vue 3 frontend application
│   ├── src/
│   │   ├── components/      # Reusable components
│   │   ├── views/           # Page views
│   │   ├── router/          # Route configuration
│   │   ├── stores/          # Pinia state management
│   │   └── services/        # API services
│   └── package.json
├── SmartTrave/              # Spring Boot backend
│   ├── src/main/java/
│   │   └── com/example/smarttrave/
│   │       ├── config/      # Configuration classes
│   │       ├── controller/  # REST controllers
│   │       ├── entity/      # Database entities
│   │       ├── mapper/      # MyBatis mappers
│   │       └── service/     # Business logic
│   └── pom.xml
└── docker-compose.yml       # Docker orchestration
```

## 🔑 API Endpoints

- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `GET /api/attractions` - List attractions
- `GET /api/attractions/{id}` - Get attraction details
- `POST /api/plan/generate` - Generate AI travel plan
- `POST /api/assistant/chat` - Chat with AI assistant (streaming)
- `POST /api/reviews` - Submit review
- `GET /api/statistics` - Get site statistics

## 🔧 Configuration

### Backend Configuration

Edit `SmartTrave/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/smarttravel
    username: root
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379

ai:
  api:
    key: your_dashscope_api_key
```

### Frontend Configuration

Edit `frontend/src/config/index.js` or `frontend/src/services/api.js` to configure backend API URL.

## 📦 Build for Production

### Frontend
```bash
cd frontend
npm run build
```

### Backend
```bash
cd SmartTrave
mvn clean package
```

## 🐳 Docker Deployment

The project includes Docker configuration for easy deployment:

```bash
docker-compose up -d
```

This will start:
- Frontend (Nginx) on port 80
- Backend (Spring Boot) on port 8080
- MySQL on port 3306
- Redis on port 6379

## 📝 License

This project is for educational and demonstration purposes.

## 👥 Contributors

Developed as part of Smart Travel Fujian project.

## 📧 Contact

For questions or support, please open an issue in the repository.
