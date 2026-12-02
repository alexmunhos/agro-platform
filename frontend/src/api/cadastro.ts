import { http } from './http'
import type {
  Laboratorio,
  LaboratorioForm,
  Produtor,
  ProdutorForm,
  Propriedade,
  PropriedadeForm,
} from './types'

export const laboratoriosApi = {
  listar: () => http.get<Laboratorio[]>('/api/laboratorios'),
  criar: (form: LaboratorioForm) => http.post<Laboratorio>('/api/laboratorios', form),
  atualizar: (id: number, form: LaboratorioForm) => http.put<Laboratorio>(`/api/laboratorios/${id}`, form),
  excluir: (id: number) => http.delete(`/api/laboratorios/${id}`),
}

export const propriedadesApi = {
  listar: () => http.get<Propriedade[]>('/api/propriedades'),
  criar: (form: PropriedadeForm) => http.post<Propriedade>('/api/propriedades', form),
  atualizar: (id: number, form: PropriedadeForm) => http.put<Propriedade>(`/api/propriedades/${id}`, form),
  excluir: (id: number) => http.delete(`/api/propriedades/${id}`),
}

export const produtoresApi = {
  listar: () => http.get<Produtor[]>('/api/produtores'),
  buscar: (id: number) => http.get<Produtor>(`/api/produtores/${id}`),
  criar: (form: ProdutorForm) => http.post<Produtor>('/api/produtores', form),
  atualizar: (id: number, form: ProdutorForm) => http.put<Produtor>(`/api/produtores/${id}`, form),
  excluir: (id: number) => http.delete(`/api/produtores/${id}`),
}
