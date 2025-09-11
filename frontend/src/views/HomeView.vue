<template>
  <div class="home">
    <div class="status-card">
      <h2>System Status</h2>
      <div class="status-grid">
        <div class="status-item">
          <span class="status-label">Frontend</span>
          <span class="status-value running">Running</span>
        </div>
        <div class="status-item">
          <span class="status-label">Backend</span>
          <span class="status-value" :class="backendStatus">{{ backendStatusText }}</span>
        </div>
        <div class="status-item">
          <span class="status-label">Database</span>
          <span class="status-value pending">Ready</span>
        </div>
      </div>
    </div>
    
    <div class="welcome-card">
      <h2>Welcome to GoodLog Development Environment</h2>
      <p>Your diving logbook platform is starting up. Please wait for all services to initialize.</p>
      <ul>
        <li>Frontend: Vue.js 3 + PWA (Port 3000)</li>
        <li>Backend: Spring Boot + Java 17 (Port 8080)</li>
        <li>Database: MariaDB + Redis (Port 3306, 6379)</li>
      </ul>
      
      <div class="test-section" v-if="backendStatus === 'running'">
        <h3>Backend API Test</h3>
        <button @click="testApi" class="test-button" :disabled="testing">Test API Connection</button>
        <div v-if="apiResult" class="api-result">
          <pre>{{ apiResult }}</pre>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'HomeView',
  data() {
    return {
      backendStatus: 'pending',
      backendStatusText: 'Starting...',
      testing: false,
      apiResult: null
    }
  },
  mounted() {
    this.checkBackendStatus()
  },
  methods: {
    async checkBackendStatus() {
      try {
        const response = await fetch('/api/status')
        if (response.ok) {
          this.backendStatus = 'running'
          this.backendStatusText = 'Running'
        } else {
          this.backendStatus = 'error'
          this.backendStatusText = 'Error'
        }
      } catch (error) {
        console.log('Backend not ready yet, retrying in 5 seconds...')
        setTimeout(() => this.checkBackendStatus(), 5000)
      }
    },
    
    async testApi() {
      this.testing = true
      this.apiResult = null
      
      try {
        const response = await fetch('/api/hello')
        const data = await response.json()
        this.apiResult = JSON.stringify(data, null, 2)
      } catch (error) {
        this.apiResult = 'API Test Failed: ' + error.message
      } finally {
        this.testing = false
      }
    }
  }
}
</script>

<style scoped>
.home {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.status-card, .welcome-card {
  background: rgba(255, 255, 255, 0.95);
  padding: 2rem;
  border-radius: 1rem;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
  margin-top: 1rem;
}

.status-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  background: #f8f9fa;
  border-radius: 0.5rem;
}

.status-label {
  font-weight: 600;
  color: #495057;
}

.status-value {
  font-weight: 600;
  padding: 0.25rem 0.75rem;
  border-radius: 1rem;
  font-size: 0.875rem;
}

.status-value.running {
  background: #d4edda;
  color: #155724;
}

.status-value.pending {
  background: #fff3cd;
  color: #856404;
}

.status-value.error {
  background: #f8d7da;
  color: #721c24;
}

.welcome-card h2 {
  color: #343a40;
  margin-bottom: 1rem;
}

.welcome-card p {
  color: #6c757d;
  margin-bottom: 1rem;
  line-height: 1.6;
}

.welcome-card ul {
  list-style: none;
  padding-left: 0;
  margin-bottom: 2rem;
}

.welcome-card li {
  padding: 0.5rem 0;
  border-bottom: 1px solid #e9ecef;
  color: #495057;
}

.welcome-card li:last-child {
  border-bottom: none;
}

.test-section {
  margin-top: 2rem;
  padding-top: 2rem;
  border-top: 1px solid #e9ecef;
}

.test-section h3 {
  color: #343a40;
  margin-bottom: 1rem;
}

.test-button {
  background: #007bff;
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 0.5rem;
  cursor: pointer;
  font-size: 1rem;
  transition: background 0.3s;
}

.test-button:hover:not(:disabled) {
  background: #0056b3;
}

.test-button:disabled {
  background: #6c757d;
  cursor: not-allowed;
}

.api-result {
  margin-top: 1rem;
  padding: 1rem;
  background: #f8f9fa;
  border-radius: 0.5rem;
  border-left: 4px solid #007bff;
}

.api-result pre {
  margin: 0;
  font-family: 'Monaco', 'Menlo', monospace;
  font-size: 0.875rem;
  color: #495057;
}
</style>
