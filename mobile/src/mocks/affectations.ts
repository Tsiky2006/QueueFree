import { ref } from 'vue';
import type { Affectation } from '../types/affectation';

export const affectations = ref<Affectation[]>([
  {
    id: 1,
    id_responsable: 3,
    id_service: 101
  }
]);