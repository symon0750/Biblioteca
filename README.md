# Biblioteca, Aplicativo de Reserva de Salas de Estudo
 
## Links do projeto
 
- **Protótipo no Figma:** [App Biblioteca, Protótipo](https://www.figma.com/design/su8j3HxJWE8i5mYDchermR/App-Biblioteca--v.-oficial-2-?node-id=0-1\&p=f\&t=8zlg4CSAQodZhSDB-0)
- **Aplicativo no Google AI Studio:** [Abrir aplicação](https://aistudio.google.com/u/2/apps/807c88a3-373a-4086-8130-5fbb4d4b5e0e?pli=1\&showAssistant=true\&showPreview=true)
- **Repositório:** [symon0750/Biblioteca](https://github.com/symon0750/Biblioteca)

 
## Equipe
 
- **Joice Mayara:** Product Owner.
- **Symon Mendes:** Scrum Master.
- **Juliana dos Santos:** Developer.

 
## 1. Problema e objetivo
 
O projeto surgiu da necessidade de facilitar a consulta e o gerenciamento das reservas das salas de estudo da biblioteca. Os estudantes precisam saber quais salas estão disponíveis e quais horários podem utilizar, evitando conflitos e dúvidas durante o processo de reserva.
 
A proposta é desenvolver um aplicativo que permita consultar a disponibilidade das salas, reservar horários, cancelar e reagendar reservas, além de acompanhar as operações realizadas.
 
**Meta do Produto:** permitir que estudantes consultem e gerenciem suas reservas de salas de estudo de maneira simples e organizada, evitando conflitos de horários.
 
## 2. Primeira versão e evolução do protótipo
 
A primeira versão do aplicativo foi elaborada no Figma. Nela foram planejadas a tela inicial, a consulta das salas, a visualização dos horários e as operações de reserva, cancelamento e reagendamento.
 
Durante os testes do protótipo, identificamos situações que precisavam de regras mais claras. Uma delas foi o comportamento do horário anterior ao realizar um reagendamento.
 
A partir dessa observação, foi definido que o horário anterior somente deve voltar a ficar disponível quando ainda estiver no futuro. Essa necessidade foi identificada por Symon durante os testes e comunicada à Juliana pelo WhatsApp.
 
O protótipo foi utilizado como base para a evolução da solução até a aplicação funcional.
 
## 3. Aplicativo funcional
 
A aplicação foi desenvolvida como um aplicativo Android utilizando Kotlin e Jetpack Compose, com auxílio do Google AI Studio.
 
Atualmente, o projeto contempla:
 
- **Consulta de salas:** apresenta cinco salas de exemplo, identificadas como Sala 01, Sala 02, Sala 03, Sala 04 e Sala 05.
- **Consulta de horários:** apresenta dez intervalos de uma hora, das 8h às 18h, incluindo o intervalo de 12h às 13h.
- **Identificação de disponibilidade:** utiliza verde para horários livres, amarelo para reservados e vermelho para ocupados.
- **Filtro:** permite visualizar somente as salas que possuem horários livres na data selecionada.
- **Reserva:** permite selecionar e reservar horários disponíveis.
- **Cancelamento:** solicita confirmação antes de cancelar uma reserva.
- **Reagendamento:** permite trocar uma reserva para outro horário livre, preservando a original quando o destino não está disponível.
- **Confirmação detalhada:** apresenta a sala, a data e o horário após uma operação concluída.
- **Minhas Reservas:** exibe as reservas atualmente ativas.
- **Histórico:** registra reservas realizadas, cancelamentos e reagendamentos.
- **Lembretes:** utiliza notificações locais para avisar o estudante antes do horário reservado.
- **Temas:** oferece alternância entre os temas claro e escuro, mantendo a preferência salva no dispositivo.

 
## 4. Regras de negócio
 
### Consulta e disponibilidade
 
Cada sala possui horários com os estados Livre, Reservada ou Ocupada. Somente horários livres e futuros podem receber novas reservas.
 
O filtro considera a disponibilidade efetiva das salas na data selecionada. Quando uma reserva é criada, cancelada ou reagendada, as informações devem ser atualizadas.
 
### Reserva
 
O aplicativo não permite reservar um horário que já esteja reservado ou ocupado, nem criar duas reservas para a mesma sala, data e horário.
 
Após uma reserva bem-sucedida, o horário passa a constar como reservado e os dados são apresentados na confirmação e em Minhas Reservas.
 
### Cancelamento
 
Antes de cancelar, o aplicativo solicita confirmação. Caso o estudante desista, a reserva permanece ativa. Quando confirma, a reserva é removida de Minhas Reservas e sua disponibilidade é atualizada, respeitando a regra temporal.
 
### Reagendamento
 
O estudante somente pode reagendar para um horário disponível. Se o destino estiver ocupado ou reservado, a alteração é impedida e a reserva original permanece intacta.
 
Quando o reagendamento é concluído, o horário anterior só volta a ficar disponível se ainda estiver no futuro. A comparação considera a data e a hora completas.
 
### Lembretes
 
O aplicativo programa uma notificação local para 30 minutos antes do horário vigente da reserva.
 
Se a reserva for cancelada, o lembrete pendente deve ser cancelado. Se for reagendada, o lembrete antigo deve ser substituído pelo referente ao novo horário. Quando faltarem menos de 30 minutos para o novo horário e ainda não houver envio, a notificação deve ser apresentada imediatamente após o reagendamento.
 
### Histórico
 
As operações concluídas são registradas com a sala, a data da reserva, o horário, o tipo de operação e o momento em que ocorreu.
 
No reagendamento, o histórico também apresenta o horário anterior e o novo horário. Operações abandonadas ou que falharam não devem gerar registros.
 
### Limite de reservas
 
O limite máximo de reservas por estudante ainda não foi definido. Por isso, a aplicação não utiliza um número arbitrário para bloquear novas reservas.
 
## 5. Aplicação hipotética do Scrum
 
Para relacionar os conceitos do Scrum ao desenvolvimento do aplicativo, elaboramos um novo Product Backlog, reunindo as funcionalidades e as telas necessárias para a implementação.
 
Essa organização foi uma aplicação hipotética do Scrum. O desenvolvimento real não foi conduzido por meio de Sprints formais acompanhadas durante todo o processo. Assim, os artefatos e eventos apresentados nesta seção representam uma simulação de como o trabalho poderia ter sido organizado.
 
### 5.1 Meta do Produto
 
Permitir que estudantes consultem salas de estudo e gerenciem suas reservas de maneira simples, evitando conflitos e facilitando a identificação dos horários disponíveis.
 
### 5.2 Product Backlog de implementação
 
A lista abaixo organiza as funcionalidades do aplicativo e suas respectivas telas ou áreas. A ordem representa uma proposta de organização do trabalho, não um registro histórico da sequência exata em que cada funcionalidade foi programada.
 

|Ordem|ID|Item do Product Backlog|Tela ou área relacionada|
|---:|---|---|---|
|1|IMP-01|Consultar as salas cadastradas e seus horários.|Tela inicial e consulta de salas|
|2|IMP-02|Visualizar a disponibilidade dos horários, diferenciando livres, reservados e ocupados.|Consulta de horários|
|3|IMP-03|Reservar um horário livre e impedir reservas em horários indisponíveis.|Consulta de horários e confirmação|
|4|IMP-04|Consultar as reservas que pertencem ao estudante.|Minhas Reservas|
|5|IMP-05|Cancelar uma reserva mediante confirmação do estudante.|Minhas Reservas e confirmação de cancelamento|
|6|IMP-06|Reagendar uma reserva para outro horário disponível, preservando a original quando o destino estiver indisponível.|Reagendamento|
|7|IMP-07|Apresentar uma confirmação detalhada com sala, data e novo horário.|Confirmação de reserva e reagendamento|
|8|IMP-08|Filtrar as salas para mostrar somente aquelas que possuem horários livres.|Tela inicial e consulta de salas|
|9|IMP-09|Enviar um lembrete local antes do horário da reserva.|Notificações|
|10|IMP-10|Consultar o histórico de reservas, cancelamentos e reagendamentos.|Histórico|
|11|IMP-11|Alternar entre os temas claro e escuro.|Controle de tema|
|12|IMP-12|Manter os dados e as preferências salvos no dispositivo.|Persistência local|
 
O Product Backlog permite visualizar o escopo do produto e organizar o trabalho necessário para sua evolução. Os itens podem ser revisados e reordenados conforme as necessidades identificadas.
 
### 5.3 Sprint simulada: reagendamento de reservas
 
Para exemplificar a aplicação do Scrum, escolhemos uma situação de Sprint voltada à implementação do reagendamento. O cenário utilizado foi baseado nas atividades práticas realizadas na disciplina.
 
**Meta da Sprint:** permitir que o estudante altere uma reserva para um horário livre, sem perder a reserva original quando o horário de destino estiver ocupado, mantendo as informações coerentes nas telas do aplicativo.
 
**Planejamento da Sprint**
 
Foram considerados três itens para a simulação:
 

|Item|Descrição|Estimativa|
|---|---|---:|
|A|Reagendamento básico, incluindo validação do horário de destino.|3 períodos|
|B|Confirmação detalhada com sala e novo horário.|1 período|
|C|Histórico de alterações das reservas.|2 períodos|
 
Considerando uma capacidade de cinco períodos, a seleção inicial seria composta pelos itens A e B, totalizando quatro períodos. O histórico ficaria para uma próxima Sprint.
 
**Reunião Diária**
 
Na simulação, durante a conferência das telas, foi identificada uma inconsistência: após o reagendamento, a tela Minhas Reservas apresentava o novo horário, mas a consulta de horários ainda mostrava o horário anterior como ocupado.
 
A correção e a repetição dos testes aumentariam em dois períodos a estimativa do item A, passando de três para cinco. Com isso, manter também o item B ultrapassaria a capacidade de cinco períodos. O plano seria ajustado, adiando a confirmação detalhada e priorizando a consistência do reagendamento.
 
**Review da Sprint**
 
Na revisão simulada, seriam demonstrados dois cenários:
 
- Reagendamento para um horário livre, com atualização das informações nas telas.
- Tentativa de reagendamento para um horário ocupado, preservando a reserva original.

 
O feedback considerado na atividade apontou que o estudante ainda precisava consultar outra tela para conferir o novo horário e que um lembrete ajudaria a evitar esquecimentos. Essas necessidades justificariam atualizar o Product Backlog e considerar a confirmação detalhada e o lembrete entre as próximas melhorias.
 
**Retrospectiva da Sprint**
 
A principal dificuldade identificada foi a divergência entre as informações apresentadas em telas diferentes. Como melhoria para o próximo ciclo, foi proposta a conferência conjunta das telas antes de cada demonstração, utilizando os mesmos dados e cenários de teste.
 
### 5.4 Sprint Backlog da simulação
 
O Sprint Backlog reúne a Meta da Sprint, os itens selecionados e o plano de trabalho necessário para alcançar o resultado.
 
Na simulação, após o ajuste realizado na Reunião Diária, o item A seria mantido como prioridade, enquanto o item B seria adiado.
 

|Item|Ação planejada|Resultado esperado|
|---|---|---|
|A|Verificar a disponibilidade do horário de destino.|Impedir a troca para horários ocupados ou reservados.|
|A|Atualizar os dados da reserva após uma troca válida.|Apresentar o novo horário em Minhas Reservas.|
|A|Atualizar a consulta de horários.|Liberar o horário anterior e marcar o novo horário corretamente.|
|A|Testar a troca para horário livre e para horário ocupado.|Verificar o sucesso da operação e a preservação da reserva original em caso de indisponibilidade.|
 
As ações representam o plano hipotético dos Developers para a Sprint. A alteração do plano demonstra como o trabalho poderia ser adaptado diante de uma dificuldade identificada durante o desenvolvimento.
 
### 5.5 Incremento
 
Na Sprint simulada, o incremento esperado seria o fluxo de reagendamento funcionando de maneira coerente nas telas Minhas Reservas e Consulta de horários, incluindo a validação do destino e a preservação da reserva original quando o horário escolhido estivesse ocupado.
 
Na aplicação atual, o fluxo de reagendamento e as demais funcionalidades descritas neste documento fazem parte da versão implementada. A simulação apresenta como o trabalho poderia ser planejado, acompanhado, revisado e melhorado utilizando Scrum.
 
### 5.6 Observação sobre a aplicação do Scrum
 
A organização apresentada nesta seção é uma simulação didática de aplicação do Scrum à implementação do aplicativo. Os alinhamentos reais do grupo aconteceram principalmente pelo WhatsApp, e não foram realizadas reuniões diárias formais durante todos os dias de desenvolvimento.
 
Portanto, a Sprint descrita não representa um registro de cerimônias realizadas formalmente durante a construção do aplicativo. Ela demonstra como os conceitos, artefatos e eventos do Scrum poderiam ser aplicados ao nosso projeto.
 
## 6. Detalhamento de uma funcionalidade: confirmação do reagendamento
 
Uma das funcionalidades trabalhadas na atividade de User Stories foi a confirmação detalhada do reagendamento.
 
### Necessidade
 
O estudante poderia concluir um reagendamento e ainda precisar abrir novamente a seção Minhas Reservas para conferir qual horário havia escolhido.
 
### História de usuário: PB-01
 
> Como estudante que acabou de reagendar uma sala, quero ver a sala, a data e o novo horário na confirmação, para conferir a troca sem abrir outra tela.

 
### Critérios de aceitação
 
- **CA-01: Reagendamento concluído.** Quando o reagendamento for realizado com sucesso, o aplicativo deve apresentar a sala, a data e o novo horário na confirmação.
- **CA-02: Horário indisponível.** Quando o horário de destino estiver ocupado ou reservado, o aplicativo deve informar a indisponibilidade e preservar a reserva original.

 
### Cenários de teste
 
**CT-01: Reagendamento bem-sucedido**
 
- **Dado** que Ana possui uma reserva para a Sala 01 às 10h e o horário das 11h está livre;
- **Quando** ela confirma o reagendamento para as 11h;
- **Então** o aplicativo apresenta a Sala 01, a data e o novo horário na confirmação.

 
**CT-02: Destino ocupado**
 
- **Dado** que Ana possui uma reserva para a Sala 01 às 10h e o horário das 14h está ocupado;
- **Quando** ela tenta reagendar para as 14h;
- **Então** o aplicativo informa a indisponibilidade e mantém a reserva original.

 
### Tarefas relacionadas
 
1. Ajustar a mensagem de confirmação para apresentar sala, data e novo horário.
2. Verificar a validação da disponibilidade antes de concluir a alteração.
3. Conferir a atualização de Minhas Reservas e da consulta de horários.
4. Executar os cenários de sucesso e de destino indisponível.

 
A análise formal da história utilizando INVEST não foi realizada devido ao tempo disponível. Esse ponto foi identificado como uma oportunidade de melhoria no processo de refinamento.
 
## 7. Contribuição dos integrantes
 
**Joice Mayara: Product Owner**
 
Participou da identificação e organização das necessidades do produto, contribuindo para a definição do escopo e das prioridades do Product Backlog.
 
**Juliana dos Santos: Developer**
 
Contribuiu principalmente com a construção do protótipo no Figma, a organização das telas e a elaboração dos fluxos de utilização do aplicativo.
 
**Symon Mendes: Scrum Master**
 
Atuou na organização e no acompanhamento do trabalho, participou dos testes do protótipo, identificou necessidades de refinamento das regras de negócio e contribuiu para a documentação e evolução da aplicação funcional.
 
## 8. Situação atual e limitações
 
O aplicativo possui funcionalidades de consulta, reserva, cancelamento, reagendamento, filtro, histórico, notificações locais e alternância entre temas.
 
Os dados são armazenados localmente no dispositivo. Portanto, as reservas não são sincronizadas automaticamente entre diferentes dispositivos ou compartilhadas em tempo real entre estudantes.
 
O repositório também contém testes automatizados voltados à lógica de negócio e aos fluxos da interface. A existência desses testes não significa, por si só, que todos foram executados ou aprovados.
 
Entre as próximas evoluções possíveis estão:
 
- Implementar armazenamento compartilhado e sincronização entre dispositivos.
- Permitir que diferentes estudantes consultem uma disponibilidade centralizada.
- Definir formalmente o limite máximo de reservas por estudante.

 
## 9. Considerações finais
 
O projeto evoluiu de um protótipo visual para uma aplicação funcional. Ao longo do trabalho, identificamos necessidades, refinamos regras de negócio, implementamos funcionalidades e estudamos como os conceitos do Scrum poderiam organizar o desenvolvimento.
 
A aplicação hipotética do Scrum permitiu representar a organização do Product Backlog, o planejamento de uma Sprint, a adaptação do trabalho, a revisão dos resultados e a identificação de melhorias.
 
A solução atual representa uma primeira versão do aplicativo, que poderá receber novas melhorias conforme surgirem necessidades e feedbacks dos usuários.
