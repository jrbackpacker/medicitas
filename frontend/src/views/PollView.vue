<script setup>
import axios from 'axios';
import { onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';

const route = useRoute();
const pollId = route.params.id;
const poll = ref(null);

// Variables para el formulario de voto
const userName = ref('');
const selectedOptions = ref([]); // Aquí se guardan los IDs de los checkboxes marcados

onMounted(async () => {
  try {
    const response = await axios.get(`http://localhost:8080/api/polls/${pollId}`);
    poll.value = response.data;
  } catch (error) {
    alert('Error al cargar la encuesta.');
  }
});

// FUNCIÓN PARA ENVIAR EL VOTO (EL POST)
const submitVote = async () => {
  console.log("1. ¡Click detectado!"); // <--- AÑADE ESTO
  console.log("Nombre:", userName.value); // <--- AÑADE ESTO
  console.log("Opciones marcadas:", selectedOptions.value); // <--- AÑADE ESTO

  if (!userName.value) {
    alert('Falta el nombre'); // ¿Sale esto?
    return;
  }

  try {
    const payload = {
      userName: userName.value,
      optionIds: selectedOptions.value
    };

    await axios.post('http://localhost:8080/api/votes', payload);
    
    alert('¡Voto guardado! Gracias ' + userName.value);
    // Opcional: Recargar la página para ver los votos (si lo implementamos)
    window.location.reload();

  } catch (error) {
    console.error(error);
    alert('Error al votar. Mira la consola.');
  }
};
</script>

<template>
  <main>
    <div v-if="poll">
      <h1>{{ poll.title }}</h1>
      <p class="desc">{{ poll.description }}</p>
      
      <h3>¿Cuándo te viene bien?</h3>
      
      <div class="voting-area">
        <div class="input-name">
          <label>Tu Nombre:</label>
          <input type="text" v-model="userName" placeholder="Ej: Juan" />
        </div>

        <ul class="options-list">
          <li v-for="option in poll.options" :key="option.id">
             <label>
               <input type="checkbox" :value="option.id" v-model="selectedOptions"> 
               📅 {{ new Date(option.availableAt).toLocaleString() }}
             </label>
          </li>
        </ul>

        <button class="btn-vote" @click="submitVote">🗳️ Enviar Voto</button>
      </div>
    </div>

    <div v-else class="loading">
      <p>Cargando encuesta...</p>
    </div>
    
    <br>
    <router-link to="/">⬅ Volver al inicio</router-link>
  </main>
</template>

<style scoped>
main { max-width: 600px; margin: 2rem auto; padding: 1rem; font-family: sans-serif; }
.desc { font-style: italic; color: #666; }
.voting-area { background: #f4f4f4;background: #4cc2ca; padding: 20px; border-radius: 10px; margin-top: 20px; }
.input-name { margin-bottom: 15px;background: #4cc2ca; }
.input-name input { padding: 8px;background: #4cc2ca; width: 100%; box-sizing: border-box; }
.options-list { list-style: none;color: rgb(42, 14, 202); padding: 0; }
.options-list li { background: white; margin: 8px 0; padding: 10px; border-radius: 5px; border: 1px solid #ddd; }
.options-list label { display: flex; align-items: center; gap: 10px; cursor: pointer; }
.btn-vote { background-color: #42b883; color: white; border: none; padding: 10px 20px; font-size: 1rem; border-radius: 5px; cursor: pointer; margin-top: 10px; width: 100%; }
.btn-vote:hover { background-color: #33a06f; }
</style>