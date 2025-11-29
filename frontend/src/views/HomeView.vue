<script setup>
import axios from 'axios';
import { computed, ref } from 'vue';

// Datos de la Consulta
const doctorName = ref('');
const specialty = ref('');
const options = ref([]); // Huecos disponibles
const createdPollId = ref(null);

// Variables del Generador
const genStartDate = ref('');
const genEndDate = ref('');
const genStartTime = ref('09:00');
const genEndTime = ref('14:00');
const genDuration = ref(20); // 20 min por paciente estándar

const shareUrl = computed(() => createdPollId.value ? `${window.location.origin}/poll/${createdPollId.value}` : '');

const generateSlots = () => {
  if (!genStartDate.value || !genEndDate.value) return;
  let currentDay = new Date(genStartDate.value);
  const endDay = new Date(genEndDate.value);
  const slotsAdded = [];

  while (currentDay <= endDay) {
    // Saltamos fines de semana (0 = Domingo, 6 = Sábado)
    if (currentDay.getDay() !== 0 && currentDay.getDay() !== 6) {
      let [startH, startM] = genStartTime.value.split(':').map(Number);
      let [endH, endM] = genEndTime.value.split(':').map(Number);
      let timePointer = new Date(currentDay);
      timePointer.setHours(startH, startM, 0, 0);
      let endTimeDate = new Date(currentDay);
      endTimeDate.setHours(endH, endM, 0, 0);

      while (timePointer < endTimeDate) {
        const year = timePointer.getFullYear();
        const month = String(timePointer.getMonth() + 1).padStart(2, '0');
        const day = String(timePointer.getDate()).padStart(2, '0');
        const hour = String(timePointer.getHours()).padStart(2, '0');
        const min = String(timePointer.getMinutes()).padStart(2, '0');
        slotsAdded.push({ availableAt: `${year}-${month}-${day}T${hour}:${min}` });
        timePointer.setMinutes(timePointer.getMinutes() + genDuration.value);
      }
    }
    currentDay.setDate(currentDay.getDate() + 1);
  }
  options.value = [...options.value, ...slotsAdded];
};

const createAgenda = async () => {
  if (options.value.length === 0) return alert('Genera primero los huecos');
  
  try {
    const payload = {
      title: `Consulta Dr/a. ${doctorName.value}`,
      description: `Especialidad: ${specialty.value}`,
      type: 'MEDICAL', // Forzamos siempre MEDICAL
      options: options.value
    };
    const response = await axios.post('http://localhost:8080/api/polls', payload);
    createdPollId.value = response.data.id;
  } catch (error) {
    alert('Error al guardar agenda');
  }
};

const copyUrl = () => { navigator.clipboard.writeText(shareUrl.value); alert('Link copiado para enviar a pacientes'); };
const reset = () => { createdPollId.value = null; options.value = []; doctorName.value = ''; };
const removeDate = (idx) => options.value.splice(idx, 1);
</script>

<template>
  <main>
    <div class="header">
      <h1>🏥 MediCitas</h1>
      <p>Gestor de Agenda Médica</p>
    </div>

    <!-- PANTALLA ÉXITO -->
    <div v-if="createdPollId" class="success-box">
      <h2>✅ Agenda Publicada</h2>
      <p>Envía este enlace a tus pacientes:</p>
      <div class="link-wrapper">
        <input :value="shareUrl" readonly />
        <button @click="copyUrl">Copiar</button>
      </div>
      <button class="btn-new" @click="reset">Crear otra agenda</button>
    </div>

    <!-- FORMULARIO DOCTOR -->
    <div v-else class="container">
      <div class="card">
        <h3>1. Datos del Profesional</h3>
        <label>Nombre del Doctor/a:</label>
        <input v-model="doctorName" type="text" placeholder="Ej: Juan Pérez" />
        <label>Especialidad:</label>
        <input v-model="specialty" type="text" placeholder="Ej: Fisioterapia" />
      </div>

      <div class="card generator">
        <h3>2. Generar Huecos Disponibles</h3>
        <div class="grid">
          <div><label>Desde:</label><input v-model="genStartDate" type="date"></div>
          <div><label>Hasta:</label><input v-model="genEndDate" type="date"></div>
          <div><label>Hora Inicio:</label><input v-model="genStartTime" type="time"></div>
          <div><label>Hora Fin:</label><input v-model="genEndTime" type="time"></div>
        </div>
        <div class="duration">
          <label>Tiempo por paciente (min):</label>
          <input v-model="genDuration" type="number" step="5">
        </div>
        <button class="btn-gen" @click="generateSlots">⚡ Generar Agenda</button>
      </div>

      <div v-if="options.length > 0" class="card results">
        <h3>Huecos generados: {{ options.length }}</h3>
        <div class="slots-grid">
          <span v-for="(opt, idx) in options" :key="idx" class="slot-badge">
            {{ new Date(opt.availableAt).toLocaleString([], {month:'numeric', day:'numeric', hour:'2-digit', minute:'2-digit'}) }}
            <b @click="removeDate(idx)" class="x">×</b>
          </span>
        </div>
        <button class="btn-save" @click="createAgenda">💾 Publicar Agenda</button>
      </div>
    </div>
  </main>
</template>

<style scoped>
main {
  max-width: 700px;
  margin: 0 auto;
  box-shadow: 8px 8px 16px rgb(255, 255, 255, 0.6), -8px -8px 16px rgba(255, 255, 255, 0.6);
  font-family: 'Segoe UI', sans-serif;
  padding: 20px;
  
}

.header {
  text-align: center;
  margin-bottom: 30px;
  color: rgb(72, 72, 72);
}

h1 {
  color: #2c3e50;
  margin: 0;
}

.card {
  background: white;
  padding: 20px;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  color: rgb(72, 72, 72);
  margin-bottom: 20px;
}

.generator {
  background: #e3f2fd;
  border: 1px solid #bbdefb;
  color: rgb(72, 72, 72);
}

.grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  color: rgb(72, 72, 72);
  gap: 15px;
}

input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 5px;
  color: rgb(72, 72, 72);
  box-sizing: border-box;
}

.btn-gen {
  width: 100%;
  background: #369ba8;
  color: rgb(72, 72, 72);
  border: none;
  padding: 10px;
  border-radius: 5px;
  cursor: pointer;
  margin-top: 15px;
  color: rgb(72, 72, 72);
  font-weight: bold;
}

.slots-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 20px;
  max-height: 200px;
  overflow-y: auto;
  color: rgb(72, 72, 72);
}

.slot-badge {
  background: white;
  border: 1px solid #ddd;
  padding: 5px 10px;
  border-radius: 15px;
  font-size: 0.85rem;
  display: flex;
  align-items: center;
  color: rgb(72, 72, 72);
  gap: 5px;
}

.x {
  color: red;
  cursor: pointer;

  font-weight: bold;
}

.btn-save {
  width: 100%;
  background: #369ba8;
  color: white;
  border: none;
  padding: 15px;
  border-radius: 8px;
  color: rgb(72, 72, 72);
  font-size: 1.1rem;
  cursor: pointer;
}

.success-box {
  text-align: center;
  background: #e8f5e9;
  padding: 40px;
  color: rgb(72, 72, 72);
  border-radius: 10px;
}

.link-wrapper {
  display: flex;
  gap: 10px;
  color: rgb(72, 72, 72);
  margin: 20px 0;
}

.btn-new {
  background: transparent;
  border: 1px solid #369ba8;
  color: #369ba8;
  padding: 10px;
  color: rgb(72, 72, 72);
  cursor: pointer;
}
</style>