package br.edu.unasp.granaflow.domain

import br.edu.unasp.granaflow.data.local.TransactionType

enum class Category(val label: String, val type: TransactionType) {
    ALIMENTACAO("Alimentação", TransactionType.EXPENSE),
    LAZER("Lazer", TransactionType.EXPENSE),
    TRANSPORTE("Transporte", TransactionType.EXPENSE),
    CONTAS("Contas", TransactionType.EXPENSE),
    INVESTI("Investi", TransactionType.EXPENSE),
    ASSINATURAS("Assinaturas", TransactionType.EXPENSE),
    RECEITA("Receita", TransactionType.INCOME);

    companion object {
        fun from(key: String): Category = entries.firstOrNull { it.name == key } ?: CONTAS
        fun forType(type: TransactionType): List<Category> = entries.filter { it.type == type }
    }
}
