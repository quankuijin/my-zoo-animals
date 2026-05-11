import api from './index'

export const getAnimals = (params) => api.get('/animals', { params })

export const getAnimal = (id) => api.get(`/animals/${id}`)

export const createAnimal = (data) => api.post('/animals', data)

export const updateAnimal = (id, data) => api.put(`/animals/${id}`, data)

export const deleteAnimal = (id) => api.delete(`/animals/${id}`)

export const getAnimalDetail = (id) => api.get(`/animals/${id}/detail`)

export const getAnimalHabit = (animalId) => api.get(`/animals/${animalId}/habits`)

export const saveAnimalHabit = (animalId, data) => api.post(`/animals/${animalId}/habits`, data)

export const getHealthRecords = (animalId, params) => api.get(`/animals/${animalId}/health-records`, { params })

export const createHealthRecord = (animalId, data) => api.post(`/animals/${animalId}/health-records`, data)

export const updateHealthRecord = (id, data) => api.put(`/animals/health-records/${id}`, data)

export const deleteHealthRecord = (id) => api.delete(`/animals/health-records/${id}`)

export const getDiets = (animalId, params) => api.get(`/animals/${animalId}/diets`, { params })

export const createDiet = (animalId, data) => api.post(`/animals/${animalId}/diets`, data)

export const updateDiet = (id, data) => api.put(`/animals/diets/${id}`, data)

export const deleteDiet = (id) => api.delete(`/animals/diets/${id}`)
