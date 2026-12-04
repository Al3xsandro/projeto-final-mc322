package br.unicamp.ic.mc322.service;

// remédio, em quantas receitas aparece e se está no SUS
public record MedicamentoRecomendado(String nome, int quantidadeReceitas, boolean disponivelSus) {
}