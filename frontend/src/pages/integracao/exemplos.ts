export const exemplos = {
  produtorValido: {
    sistemaOrigem: 'ERP',
    tipoEntidade: 'PRODUTOR',
    itens: [
      {
        id: 'P-1001',
        nome: 'Manoel da Silva Ribeiro',
        inscricaoFiscal: '935.411.347-80',
        endereco: 'Linha Santa Cruz, s/n',
        dataInicial: '2026-06-11T12:00:00Z',
        dataFinal: '2026-06-15T18:00:00Z',
        valorProducao: 250000,
        percentualComissao: 3.5,
        observacoes: 'Iniciando testes de integração',
        laboratorio: {
          id: 9876,
          nome: 'Laboratório Modelo 1',
          inscricaoFiscal: '11.222.333/0001-81',
          endereco: 'Av. Central, 100',
        },
        propriedades: [
          {
            id: 123,
            nome: 'Fazenda Sol Nascente',
            inscricaoFiscal: '529.982.247-25',
            endereco: 'Rodovia BR 101, Km 45',
            areaHectares: 320,
          },
          {
            id: 124,
            nome: 'Fazenda Vista Alegre',
            inscricaoFiscal: '111.444.777-35',
            endereco: 'Estrada Municipal, Km 12',
            areaHectares: 85.5,
          },
        ],
      },
    ],
  },
  exemploDoEnunciado: {
    sistemaOrigem: 'ERP',
    tipoEntidade: 'PRODUTOR',
    itens: [
      {
        nome: 'Manoel da Silva Ribeiro',
        dataInicial: '2026-06-11T12:00:00Z',
        dataFinal: '2026-06-15T18:00:00Z',
        propriedades: [
          {
            id: 123,
            nome: 'Fazenda Sol Nascente',
            inscricaoFiscal: '123.456.789-00',
            endereco: 'Rodovia BR 101, Km 45',
          },
          {
            id: 124,
            nome: 'Fazenda Vista Alegre',
            inscricaoFiscal: '987.654.321-11',
            endereco: 'Estrada Municipal, Km 12',
          },
        ],
        laboratorio: {
          id: 9876,
          nome: 'Laboratório Modelo 1',
          inscricaoFiscal: '11.222.333/0001-44',
          endereco: 'Av. Central, 100',
        },
        observacoes: 'Iniciando testes de integração',
      },
    ],
  },
  laboratorios: {
    sistemaOrigem: 'LIMS',
    tipoEntidade: 'LABORATORIO',
    itens: [
      { id: 'L-10', nome: 'Laboratório Norte', inscricaoFiscal: '44.555.666/0001-81', endereco: 'Rua A, 10' },
      { id: 'L-11', nome: 'Laboratório Sul', inscricaoFiscal: '11.444.777/0001-61', endereco: 'Rua B, 20' },
      { id: 'L-12', nome: 'CNPJ inválido', inscricaoFiscal: '11.111.111/1111-11', endereco: 'Rua C, 30' },
    ],
  },
}

export type NomeExemplo = keyof typeof exemplos
