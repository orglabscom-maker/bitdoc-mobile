# BitDoc Ecosystem - Context & Specs

O BitDoc é um ecossistema de edição de documentos ultra-minimalista, focado em portabilidade, baixo consumo de recursos e um formato de dados transparente (JSON).

## 1. O Formato de Arquivo (.bdc)
Os documentos são armazenados em JSON com a extensão `.bdc` (BitDoc). A estrutura é rígida:

```json
{
  "titulo": "String",
  "secoes": [
    {
      "nome": "String (Negrito no Preview)",
      "conteudo": "String (Texto simples)"
    }
  ]
}
```

## 2. Regras de Formatação (UI/Preview)
A formatação é responsabilidade do visualizador/app, não do arquivo.
- **Título:** Deve ser exibido em **Caixa Alta**, **Negrito** e **Centralizado** no topo.
- **Espaçamento do Título:** Devem existir 2 linhas em branco após o título.
- **Nome da Seção:** Exibido em **Negrito**, seguido de uma quebra de linha imediata.
- **Conteúdo da Seção:** Texto simples.
- **Espaçamento entre Seções:** Uma linha em branco deve separar o fim de uma seção do início da próxima.

## 3. Implementações Atuais

### Mobile (Android)
- **Caminho:** `E:\Projetos\Mobile\bitdoc-prot-1`
- **Tecnologia:** Java Nativo, Android SDK 23+.
- **Destaque:** Usa *Storage Access Framework* (SAF) para abrir/salvar em qualquer lugar (Drive, SD, Interno). APK otimizado com ProGuard.

### Desktop (Windows)
- **Caminho:** `E:\projetos\Desktop\bitdoc-desktop`
- **Tecnologia:** .NET (WinForms).
- **Destaque:** Interface dinâmica com `FlowLayoutPanel` e preview via `RichTextBox` com formatação em tempo real.

## 4. Filosofia de Design
1. **Minimalismo:** Sem menus complexos. Apenas Título, Seções e Botões de Ação.
2. **Portabilidade:** O mesmo arquivo `.bdc` deve abrir identicamente em qualquer plataforma.
3. **Leveza:** Ocupar o menor espaço possível em disco e memória.

---
*Gerado para persistência de contexto entre sessões de IA.*
