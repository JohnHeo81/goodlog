<template>
  <div class="about">
    <div class="about-card">
      <h1>About GoodLog</h1>
      <p class="subtitle">🌊 Global Diving Logbook Platform</p>
      
      <div class="info-section">
        <h2>Project Vision</h2>
        <p>전세계 다이버들의 다이빙 기록을 디지털화하고 커뮤니티로 연결하는 플랫폼입니다.</p>
      </div>
      
      <div class="info-section">
        <h2>Core Features</h2>
        <ul class="feature-list">
          <li>📸 OCR 기술을 활용한 종이 로그북 자동 디지털 변환</li>
          <li>🗺️ 구글 어스 스타일 3D 지도 시각화</li>
          <li>👥 글로벌 다이빙 커뮤니티 연결</li>
          <li>📊 기록 기반 통계 및 빅데이터 분석</li>
          <li>🎮 게이미피케이션 요소</li>
        </ul>
      </div>
      
      <div class="info-section">
        <h2>Technology Stack</h2>
        <div class="tech-grid">
          <div class="tech-item">
            <h3>Frontend</h3>
            <p>Vue.js 3, PWA, Vite</p>
          </div>
          <div class="tech-item">
            <h3>Backend</h3>
            <p>Spring Boot, Java 17</p>
          </div>
          <div class="tech-item">
            <h3>Database</h3>
            <p>MariaDB, Redis</p>
          </div>
          <div class="tech-item">
            <h3>Infrastructure</h3>
            <p>Docker, AWS, Kubernetes</p>
          </div>
        </div>
      </div>
      
      <div class="info-section">
        <h2>Development Status</h2>
        <p>현재 MVP(Minimum Viable Product) 단계로 기본 인프라와 개발환경을 구축중입니다.</p>
        <p>목표: Modular Monolith로 빠르게 시작하고, 성장에 따라 선택적 MSA 전환</p>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'AboutView'
}
</script>

<style scoped>
.about {
  display: flex;
  justify-content: center;
}

.about-card {
  background: rgba(255, 255, 255, 0.95);
  padding: 3rem;
  border-radius: 1rem;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  max-width: 800px;
  width: 100%;
}

.about-card h1 {
  color: #343a40;
  font-size: 2.5rem;
  margin-bottom: 0.5rem;
  text-align: center;
}

.subtitle {
  text-align: center;
  font-size: 1.25rem;
  color: #6c757d;
  margin-bottom: 3rem;
}

.info-section {
  margin-bottom: 2.5rem;
}

.info-section h2 {
  color: #495057;
  font-size: 1.5rem;
  margin-bottom: 1rem;
  border-bottom: 2px solid #667eea;
  padding-bottom: 0.5rem;
}

.info-section p {
  color: #6c757d;
  line-height: 1.8;
  margin-bottom: 1rem;
}

.feature-list {
  list-style: none;
  padding: 0;
}

.feature-list li {
  padding: 0.75rem 0;
  color: #495057;
  font-size: 1.1rem;
  border-bottom: 1px solid #e9ecef;
}

.feature-list li:last-child {
  border-bottom: none;
}

.tech-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 1.5rem;
  margin-top: 1.5rem;
}

.tech-item {
  background: #f8f9fa;
  padding: 1.5rem;
  border-radius: 0.75rem;
  text-align: center;
  border: 2px solid transparent;
  transition: all 0.3s ease;
}

.tech-item:hover {
  border-color: #667eea;
  transform: translateY(-2px);
}

.tech-item h3 {
  color: #343a40;
  font-size: 1.2rem;
  margin-bottom: 0.5rem;
}

.tech-item p {
  color: #6c757d;
  margin: 0;
  font-size: 0.95rem;
}
</style>
