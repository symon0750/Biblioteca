# Aplicativo Biblioteca — Reserva de salas

Este documento descreve as telas e as regras de negócio. O arquivo `App Biblioteca (v. oficial 2).pdf` é a referência visual.

## 1. Telas e aparência

### Padrão visual do aplicativo

O PDF é uma prancha do Figma com várias telas pequenas de celular. O tema claro está à esquerda e o tema escuro à direita. As telas repetidas representam estados diferentes do mesmo fluxo; não devem ser tratadas como páginas independentes. O fundo cinza-escuro ao redor delas é a área de trabalho do Figma, não faz parte do aplicativo.

Recrie a aparência recorrente, sem tentar copiar a prancha inteira:

- **Formato:** interface de celular vertical, simples e compacta.
- **Cabeçalho:** faixa verde em toda a largura, com o título **Biblioteca** centralizado em letras brancas. O protótipo também mostra um pequeno ícone no canto superior direito.
- **Tema claro:** fundo creme/pêssego bem claro, cartões brancos ou bege e texto escuro.
- **Tema escuro:** fundo grafite, áreas de conteúdo em cinza-escuro e texto claro. O cabeçalho continua verde.
- **Componentes:** títulos curtos, cartões com cantos arredondados, botões pequenos em formato de cápsula e espaçamento compacto.
- **Ícones e detalhes:** o protótipo usa estrelas amarelas ao lado dos títulos das seções e pequenos indicadores coloridos nos cartões e horários.
- **Cores de estado:** verde para **Livre**, amarelo/mostarda para **Reservada** e vermelho para **Ocupada**. Sempre mostrar também o texto do estado; não depender somente da cor.
- Mantenha a mesma disposição nos dois temas, mudando principalmente as cores. Não acrescente menus, telas ou elementos decorativos que não aparecem no padrão do protótipo.

### Tela inicial — Biblioteca

- Mostrar a seção **Salas de estudo**, com cartões compactos para **Sala 01** e **Sala 02**, lado a lado quando houver espaço.
- Cada cartão mostra o nome da sala, um pequeno indicador de estado e o texto **Próximo horário livre**, seguido do horário. Se não houver horário livre, mostrar `-- --`.
- Exibir a opção **Filtrar** como um pequeno botão verde próximo ao título da seção.
- Abaixo, mostrar **Minhas Reservas**, também com o ícone de estrela usado no protótipo.
- Sem reservas, exibir a mensagem **Não há reservas cadastradas.** Com reservas, mostrar cartões compactos com sala, horário e data, além de **Desmarcar** e **Remarcar**.

### Consulta da sala

- Ao abrir uma sala, mostrar uma seta de voltar e o nome da sala.
- Apresentar a data em uma faixa/cartão amarelo-mostarda arredondado.
- Organizar os horários em uma grade de duas colunas. Cada horário aparece em um botão claro e arredondado, com um pequeno ponto colorido e o intervalo de horas.
- Abaixo da grade, mostrar os botões **Pegar sala** e **Marcar**. O botão selecionado fica destacado em verde ou laranja; ações indisponíveis ficam em cinza.
- Abaixo dos botões, manter a legenda compacta **Livre**, **Reservada** e **Ocupada**, com seus indicadores coloridos.

Os horários apresentados no protótipo são: 09h–10h, 10h–11h, 11h–12h, 13h–14h, 14h–15h, 15h–16h, 16h–17h e 17h–18h. Não exibir o intervalo 12h–13h.

### Reserva e confirmação

Ao escolher um horário livre, destacar a opção selecionada. Depois de confirmar, abrir um diálogo centralizado, com fundo arredondado e texto direto, mostrando sala, data e horário. Incluir o botão **Ok**.

### Minhas Reservas

A seção fica na própria tela inicial. Cada reserva deve aparecer em um cartão com sala, horário e data. Exibir os botões **Desmarcar** em vermelho e **Remarcar** em laranja, seguindo o protótipo.

### Cancelamento

Ao tocar em **Desmarcar**, escurecer o fundo e abrir um diálogo centralizado e arredondado com o título **CANCELAR RESERVA?**, a sala e o horário. Exibir os botões **Não** em vermelho e **Sim** em verde. Depois de confirmar, mostrar outro diálogo com **Reserva cancelada!** e o botão **Ok**.

### Reagendamento

Ao tocar em **Remarcar**, mostrar a grade de horários livres da sala e da data da reserva. Manter o mesmo padrão visual da tela de consulta. Depois da escolha e confirmação, apresentar um diálogo centralizado com sala, data e novo horário. Se o horário escolhido não estiver disponível, informar isso sem confirmar a alteração.

### Filtro

Ao tocar em **Filtrar**, apresentar uma opção visual simples para alternar entre todos os horários e somente os horários livres. Manter o estilo compacto de botões arredondados do protótipo. Deve ser possível voltar à visualização completa.

### Notificação

O lembrete aparece como notificação nativa do Android, fora das telas do aplicativo. O exemplo do PDF usa uma mensagem semelhante a **30min para pegar sua sala: Sala 02**. Não criar uma tela interna para imitar essa notificação.

## 2. Regras de negócio

### Salas, datas e horários

- A primeira versão apresenta **Sala 01** e **Sala 02**.
- O usuário consulta uma data. `27/11/2026`, que aparece no PDF, é apenas um exemplo; a data deve ser dinâmica.
- Os intervalos são de uma hora: 09h–10h, 10h–11h, 11h–12h e 13h–14h, 14h–15h, 15h–16h, 16h–17h e 17h–18h.
- Não permitir reservas em horários que já passaram.
- Cada horário possui um estado: **Livre**, **Reservada** ou **Ocupada**.

### Reserva

- Só permitir reservar horários **Livres**. Não permitir duplicidade para a mesma sala, data e intervalo.
- **Marcar** seleciona o horário desejado; **Pegar sala** confirma a reserva selecionada, após validar novamente a disponibilidade.
- Ao concluir, registrar sala, data e horário; mudar o estado para **Reservada**; atualizar **Minhas Reservas**; e mostrar uma confirmação com esses dados.
- Se não for possível reservar, informar o motivo e não criar uma reserva parcial.

### Cancelamento

- **Não** fecha a confirmação e mantém a reserva. **Sim** confirma o cancelamento.
- Após cancelar, remover a reserva de **Minhas Reservas**, atualizar a disponibilidade do horário e mostrar **Reserva cancelada!**.
- Cancelar também o lembrete pendente daquela reserva.
- Um horário que já passou não pode voltar a ser oferecido como livre para uma nova reserva.

### Reagendamento

- Só permitir escolher um horário **Livre**.
- Validar o novo horário antes de alterar a reserva original.
- Se o destino estiver **Reservado** ou **Ocupado**, informar a indisponibilidade e preservar a reserva original sem alterações.
- Se for válido, atualizar a reserva existente (não criar outra), atualizar **Minhas Reservas** e os estados dos horários, e mostrar sala, data e novo horário na confirmação.
- Liberar o horário anterior somente se a data e a hora completas ainda estiverem no futuro. Se já tiver passado, não voltar a exibi-lo como **Livre**. Comparar data e hora completas, não apenas a hora do relógio.
- Cancelar o lembrete antigo e programar o lembrete correspondente ao novo horário.

### Filtro

- **Todos:** mostra horários Livres, Reservados e Ocupados.
- **Somente livres:** mostra apenas horários que podem ser reservados.
- Permitir retornar à visualização completa. Se não houver horários livres, informar que não há disponibilidade para a data consultada.

### Lembrete

- Programar uma notificação local para 30 minutos antes do horário vigente da reserva, identificando a sala e, quando possível, a data e o horário.
- Se a reserva for cancelada antes do envio, cancelar a notificação pendente.
- Se a reserva for reagendada antes do envio, cancelar o lembrete antigo e considerar somente o novo horário.
- Se faltarem exatamente 30 minutos para o novo horário, manter o envio no momento previsto.
- Se faltarem menos de 30 minutos e o lembrete ainda não tiver sido enviado, enviar imediatamente após o reagendamento, apenas uma vez.
- Nunca enviar o lembrete referente ao horário antigo após um reagendamento.

### Limite de reservas e armazenamento

- O limite máximo de reservas por estudante ainda não foi definido. Não inventar um valor nem bloquear reservas com base em um limite arbitrário.
- As reservas devem continuar salvas após fechar e reabrir o aplicativo. Na primeira abertura, não criar reservas fictícias: **Minhas Reservas** deve mostrar o estado vazio.
- Os dados ficam no próprio dispositivo e não são sincronizados automaticamente com outros dispositivos.
