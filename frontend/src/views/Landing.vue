<template>
  <div class="landing-page">
    <div class="tech-background"></div>
    <div class="animated-particles"></div>
    <header class="header">
      <div class="container">
        <div class="logo">
          <h1>闽韵云图</h1>
        </div>
        <nav class="nav">
          <router-link to="/login" class="nav-link">登录</router-link>
          <router-link to="/register" class="nav-link btn-primary">注册</router-link>
        </nav>
      </div>
    </header>

    <section class="hero">
      <div class="container">
        <h1 class="hero-title">探索福建，智能规划您的完美旅程</h1>
        <p class="hero-subtitle">AI驱动的智能旅行助手，为您量身定制专属行程</p>
        <div class="hero-buttons">
          <router-link to="/register" class="btn btn-large btn-primary">开始探索</router-link>
          <router-link to="/login" class="btn btn-large btn-outline">已有账号</router-link>
        </div>
      </div>
    </section>

    <section class="features">
      <div class="container">
        <h2 class="section-title">核心功能</h2>
        <div class="features-grid">
          <div class="feature-card tech-card">
            <div class="feature-icon">🗺️</div>
            <h3>景区探索</h3>
            <p>发现福建最美景点，了解详细信息</p>
          </div>
          <div class="feature-card tech-card">
            <div class="feature-icon">📅</div>
            <h3>行程规划</h3>
            <p>AI智能规划最优路线，节省时间</p>
          </div>
          <div class="feature-card tech-card">
            <div class="feature-icon">🤖</div>
            <h3>智能助手</h3>
            <p>24小时在线，解答您的旅行疑问</p>
          </div>
        </div>
      </div>
    </section>

    <footer class="footer">
      <div class="container">
        <p>&copy; 2026 闽韵云图. All rights reserved.</p>
        <p style="margin-top: 10px; font-size: 0.9em; opacity: 0.8;">闽ICP备2026000405号</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
</script>

<style scoped>
.landing-page {
  min-height: 100vh;
  position: relative;
}

.tech-background {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: 
    radial-gradient(circle at 20% 50%, rgba(102, 126, 234, 0.3) 0%, transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(118, 75, 162, 0.3) 0%, transparent 50%),
    linear-gradient(135deg, #0f0c29 0%, #302b63 50%, #24243e 100%);
  z-index: 0;
}

.animated-particles {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  pointer-events: none;
  background-image: 
    radial-gradient(2px 2px at 20% 30%, rgba(102, 126, 234, 0.8), transparent),
    radial-gradient(2px 2px at 60% 70%, rgba(118, 75, 162, 0.8), transparent);
  background-size: 200% 200%;
  animation: particleMove 25s ease infinite;
}

@keyframes particleMove {
  0%, 100% { background-position: 0% 0%, 100% 100%; }
  50% { background-position: 100% 100%, 0% 0%; }
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 2rem;
}

.header {
  padding: 1.5rem 0;
  background: rgba(15, 12, 41, 0.5);
  backdrop-filter: blur(10px);
  position: relative;
  z-index: 2;
}

.header .container {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo h1 {
  color: white;
  font-size: 1.8rem;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #f093fb 50%, #4facfe 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.nav {
  display: flex;
  gap: 1rem;
  align-items: center;
}

.nav-link {
  color: white;
  text-decoration: none;
  padding: 0.5rem 1.5rem;
  border-radius: 8px;
  transition: all 0.3s;
}

.nav-link:hover {
  background: rgba(255, 255, 255, 0.1);
}

.btn-primary {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  font-weight: 600;
}

.hero {
  padding: 8rem 0;
  text-align: center;
  color: white;
  position: relative;
  z-index: 2;
}

.hero-title {
  font-size: 3.5rem;
  font-weight: 800;
  margin-bottom: 1rem;
  line-height: 1.2;
  background: linear-gradient(135deg, #667eea 0%, #f093fb 50%, #4facfe 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero-subtitle {
  font-size: 1.5rem;
  margin-bottom: 2rem;
  opacity: 0.9;
}

.hero-buttons {
  display: flex;
  gap: 1rem;
  justify-content: center;
  flex-wrap: wrap;
}

.btn {
  padding: 1rem 2rem;
  border-radius: 12px;
  text-decoration: none;
  font-weight: 600;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.btn-large {
  padding: 1.2rem 2.5rem;
  font-size: 1.1rem;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 20px rgba(102, 126, 234, 0.4);
}

.btn-outline {
  background: transparent;
  color: white;
  border-color: white;
}

.btn-outline:hover {
  background: rgba(255, 255, 255, 0.1);
}

.features {
  padding: 6rem 0;
  background: rgba(15, 12, 41, 0.5);
  position: relative;
  z-index: 2;
}

.section-title {
  text-align: center;
  font-size: 2.5rem;
  margin-bottom: 3rem;
  color: white;
  background: linear-gradient(135deg, #667eea 0%, #f093fb 50%, #4facfe 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 2rem;
}

.feature-card {
  text-align: center;
  padding: 3rem 2rem;
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s;
}

.feature-card:hover {
  transform: translateY(-10px);
  border-color: rgba(102, 126, 234, 0.5);
  box-shadow: 0 20px 40px rgba(102, 126, 234, 0.3);
}

.feature-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
  filter: drop-shadow(0 0 20px rgba(102, 126, 234, 0.8));
}

.feature-card h3 {
  font-size: 1.5rem;
  margin-bottom: 0.5rem;
  color: white;
}

.feature-card p {
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.6;
}

.footer {
  padding: 2rem 0;
  background: rgba(0, 0, 0, 0.3);
  color: white;
  text-align: center;
  position: relative;
  z-index: 2;
}

@media (max-width: 1024px) {
  .container {
    padding: 0 1.5rem;
  }
  .hero {
    padding: 6rem 0;
  }
  .hero-title {
    font-size: 3rem;
  }
  .features {
    padding: 4rem 0;
  }
}

@media (max-width: 768px) {
  .container {
    padding: 0 1rem;
  }
  .header {
    padding: 1rem 0;
  }
  .header .container {
    flex-direction: column;
    gap: 1rem;
  }
  .logo h1 {
    font-size: 1.5rem;
  }
  .nav {
    width: 100%;
    justify-content: center;
  }
  .hero {
    padding: 4rem 0;
  }
  .hero-title {
    font-size: 2rem;
    line-height: 1.3;
  }
  .hero-subtitle {
    font-size: 1.1rem;
    padding: 0 1rem;
  }
  .hero-buttons {
    flex-direction: column;
    align-items: center;
    gap: 0.75rem;
  }
  .btn-large {
    width: 100%;
    max-width: 300px;
    padding: 1rem 2rem;
  }
  .features {
    padding: 3rem 0;
  }
  .section-title {
    font-size: 2rem;
    margin-bottom: 2rem;
  }
  .features-grid {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }
  .feature-card {
    padding: 2rem 1.5rem;
  }
  .feature-icon {
    font-size: 3rem;
  }
}

@media (max-width: 480px) {
  .hero-title {
    font-size: 1.5rem;
  }
  .hero-subtitle {
    font-size: 1rem;
  }
  .section-title {
    font-size: 1.5rem;
  }
  .feature-card {
    padding: 1.5rem 1rem;
  }
  .feature-card h3 {
    font-size: 1.2rem;
  }
}
</style>
