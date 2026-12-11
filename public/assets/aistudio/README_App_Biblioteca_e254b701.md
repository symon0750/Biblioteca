# Aplicativo Biblioteca — Reserva de Salas de Estudo

## 1. Objetivo do projeto

Desenvolver um aplicativo Android para que estudantes possam consultar a disponibilidade das salas de estudo da biblioteca, reservar horários, cancelar reservas e reagendar compromissos.

O aplicativo deve apresentar as informações de forma clara, evitar conflitos de horários e permitir que o estudante acompanhe suas reservas em um só lugar.

Este README é a especificação funcional e técnica de referência para a implementação. O PDF anexado, **App Biblioteca (v. oficial 2).pdf**, é a referência visual do protótipo no Figma.

## 2. Orientação geral de implementação

- Plataforma: aplicativo Android nativo.
- Linguagem: Kotlin.
- Interface e arquitetura: preservar a estrutura e as tecnologias já existentes no projeto. Caso o projeto ainda não tenha uma estrutura definida, utilizar uma solução Android nativa simples e atual.
- Persistência: armazenamento local no dispositivo. Os dados devem continuar disponíveis depois que o aplicativo for fechado e aberto novamente.
- Não criar backend, serviço web, Firebase, autenticação em nuvem ou dependência de internet para as funcionalidades principais.
- Não transformar o projeto em uma aplicação web.
- Manter o código organizado, com separação razoável entre interface, regras de negócio e persistência. Evitar abstrações desnecessárias.
- Não substituir funcionalidades existentes sem antes verificar o projeto atual. Quando houver código, evoluir a implementação existente.
- Todos os textos da interface devem estar em português brasileiro.

## 3. Referência visual

O PDF do Figma apresenta telas do aplicativo nos temas claro e escuro e deve ser usado para orientar a aparência da aplicação.

### Elementos visuais a preservar

- Cabeçalho com o nome **Biblioteca** e predominância de verde.
- Seção **Salas de estudo**.
- Cartões para as salas, inicialmente **Sala 01** e **Sala 02**.
- Informações de status e próximo horário livre em cada cartão.
- Botão ou opção **Filtrar**.
- Grade de horários para a sala selecionada.
- Seção **Minhas Reservas** na tela principal.
- Cartões de reserva com sala, data, horário e ações **Desmarcar** e **Remarcar**.
- Diálogos de confirmação e mensagens de resultado, seguindo o estilo do protótipo.
- Versões clara e escura. Preferir acompanhar o tema do sistema Android; não criar um controle visual de troca de tema se ele não existir no projeto ou no protótipo.

### Significado dos estados

- **Livre:** verde. O horário pode ser reservado.
- **Reservada:** amarelo. O horário já possui uma reserva e não pode receber outra.
- **Ocupada:** vermelho. A sala está em uso ou o horário está bloqueado para nova reserva.

A cor nunca deve ser o único indicador. Exibir também o texto do estado para facilitar a compreensão e a acessibilidade.

### Datas mostradas no PDF

A data **27/11/2026** aparece como exemplo visual. Ela não é uma data fixa do aplicativo. As datas devem ser dinâmicas e selecionáveis pelo usuário.

## 4. Estrutura da tela principal

A tela principal deve reunir as principais informações, evitando navegação desnecessária.

### 4.1 Salas de estudo

Mostrar os cartões das salas cadastradas. Para a primeira versão, utilizar:

- Sala 01
- Sala 02

Cada cartão deve apresentar:

- Nome da sala.
- Estado geral atual, como Livre ou Ocupada, quando aplicável.
- Próximo horário livre.
- Acesso à consulta dos horários daquela sala.

O próximo horário livre deve ser calculado com base na data atual, na data selecionada e nas reservas ou bloqueios existentes. Se não houver horário livre, mostrar `-- --`.

### 4.2 Consulta de horários

Ao abrir uma sala, mostrar uma data selecionável e os horários disponíveis para aquele dia.

A grade diária deve seguir os intervalos apresentados no protótipo:

- 09h–10h
- 10h–11h
- 11h–12h
- Intervalo sem reservas: 12h–13h
- 13h–14h
- 14h–15h
- 15h–16h
- 16h–17h
- 17h–18h

Os intervalos são de uma hora. Não criar um horário de 12h–13h.

Cada horário deve indicar seu estado: Livre, Reservada ou Ocupada. Horários reservados ou ocupados não podem ser reservados novamente.

### 4.3 Minhas Reservas

A seção deve permanecer visível na tela principal, conforme o protótipo.

Quando não houver reservas, mostrar:

`Não há reservas cadastradas.`

Quando houver reservas, cada cartão deve apresentar:

- Sala.
- Data.
- Horário.
- Ação **Desmarcar**.
- Ação **Remarcar**.

A lista deve ser atualizada imediatamente após reservar, cancelar ou reagendar.

## 5. Funcionalidades e regras de negócio

### 5.1 Reservar uma sala

1. O estudante seleciona uma sala.
2. Seleciona a data.
3. Escolhe um horário livre.
4. Confirma a reserva.
5. O aplicativo registra a reserva localmente.
6. O horário passa de Livre para Reservada.
7. A reserva aparece em Minhas Reservas.
8. O aplicativo apresenta uma confirmação contendo sala, data e horário.

Regras:

- Não permitir duas reservas para a mesma sala, data e horário.
- Não permitir reservar horários que já passaram.
- Não permitir reservar um horário que esteja Reservado ou Ocupado.
- Se a reserva não puder ser concluída, informar o motivo sem criar um registro parcial.
- A confirmação deve conter os dados concretos da reserva, e não apenas uma mensagem genérica.

### 5.2 Cancelar uma reserva

1. O estudante seleciona **Desmarcar** em uma reserva.
2. Exibir um diálogo perguntando se deseja cancelar.
3. Disponibilizar as opções **Não** e **Sim**.
4. Se escolher Não, fechar o diálogo e manter a reserva sem alterações.
5. Se escolher Sim, cancelar a reserva, atualizar Minhas Reservas e atualizar a disponibilidade do horário.
6. Exibir a mensagem **Reserva cancelada!**, com opção de fechar em **Ok**.

O cancelamento também deve remover ou cancelar a notificação local que ainda estiver agendada para aquela reserva.

### 5.3 Reagendar uma reserva

1. O estudante seleciona **Remarcar** em uma reserva existente.
2. O aplicativo apresenta os horários que podem ser escolhidos para a sala e data correspondentes, seguindo o padrão visual do protótipo.
3. O estudante escolhe um horário livre.
4. O aplicativo solicita a confirmação da alteração.
5. Se a alteração for válida, atualizar a reserva original, sem criar duas reservas para o mesmo compromisso.
6. Exibir uma confirmação com sala, data e novo horário.
7. Atualizar imediatamente Minhas Reservas e a grade de horários.

Regras importantes:

- O novo horário precisa estar livre.
- Se o destino estiver Reservado ou Ocupado, informar a indisponibilidade e preservar integralmente a reserva original.
- A reserva original só deve ser atualizada depois que o novo horário for validado e a alteração puder ser concluída.
- Ao reagendar, liberar o horário anterior somente se a data e o horário anteriores ainda estiverem no futuro em relação à data e hora atuais do dispositivo.
- Se o horário anterior já tiver passado, não voltar a exibi-lo como Livre. A comparação deve considerar data e hora completas, não apenas o horário do relógio.
- Atualizar a notificação local para o novo horário. A notificação antiga não deve ser enviada.

### 5.4 Filtrar horários

A opção **Filtrar** deve permitir alternar entre:

- Todos os horários.
- Somente horários livres.

Quando o filtro de horários livres estiver ativo, mostrar apenas os horários que podem ser reservados. Deve ser possível voltar à visualização completa.

Se não houver horários livres, mostrar uma mensagem clara informando que não há horários disponíveis para aquela sala e data.

### 5.5 Lembrete de reserva

O aplicativo deve utilizar notificações locais do Android, sem depender de servidor.

Regras:

- Agendar um lembrete para 30 minutos antes do horário vigente da reserva.
- A mensagem deve identificar a sala e, quando possível, a data e o horário.
- Deve existir apenas uma notificação pendente para cada reserva ativa.
- Se a reserva for cancelada antes do envio, cancelar a notificação.
- Se a reserva for reagendada antes do envio, cancelar o lembrete antigo e programar o novo.
- Se o reagendamento ocorrer quando faltarem exatamente 30 minutos para o novo horário, manter o envio no momento previsto para os 30 minutos.
- Se o reagendamento ocorrer faltando menos de 30 minutos para o novo horário e o lembrete ainda não tiver sido enviado, enviar o lembrete imediatamente após a alteração, apenas uma vez.
- Não enviar a notificação referente ao horário antigo depois de um reagendamento.

A interface deve lidar corretamente com a permissão de notificações do Android. Se a permissão for negada, informar o usuário sem impedir o uso das demais funcionalidades.

### 5.6 Ações “Marcar” e “Pegar sala”

O PDF apresenta as ações **Marcar** e **Pegar sala** junto aos horários, mas não especifica completamente a diferença funcional entre elas.

Para a primeira implementação, utilizar esta interpretação provisória, sem criar fluxos adicionais:

- **Marcar:** selecionar o horário que o estudante pretende reservar.
- **Pegar sala:** confirmar a ação sobre o horário selecionado e concluir a reserva, após validar a disponibilidade.

A conclusão deve seguir as regras de reserva descritas neste documento. Não deixar os controles visíveis sem ação. Se o código existente ou a configuração já presente no projeto indicar outra semântica para esses dois controles, preservar a semântica existente e não criar uma regra conflitante.

## 6. Limite de reservas

O projeto prevê a possibilidade de existir um limite de reservas ativas por estudante, mas o valor máximo ainda não foi definido nos documentos de referência.

Portanto:

- Não inventar um número máximo.
- Não bloquear reservas com base em um limite arbitrário.
- Manter a regra preparada para receber uma configuração futura, mas deixá-la desativada enquanto o valor não for confirmado.
- Não apresentar o limite como funcionalidade implementada enquanto não houver uma regra definida e testada.

## 7. Dados e persistência local

O aplicativo deve armazenar localmente:

- Salas cadastradas.
- Reservas criadas.
- Data, horário inicial e horário final de cada reserva.
- Estado necessário para controlar notificações pendentes ou já enviadas.

Requisitos:

- Os dados devem persistir após fechar e reabrir o aplicativo.
- Não criar reservas fictícias para o usuário na primeira inicialização.
- Na primeira abertura, Minhas Reservas deve estar vazia e mostrar a mensagem de estado vazio.
- As salas e os intervalos de funcionamento podem estar cadastrados inicialmente, pois fazem parte da estrutura do aplicativo.
- O sistema deve impedir duplicidade da mesma sala, data e horário.
- As alterações em reservas e disponibilidade devem ser consistentes entre a grade de horários e Minhas Reservas.

Como o armazenamento é local, os dados não são sincronizados entre dispositivos nem compartilhados automaticamente entre estudantes diferentes. Não apresentar a aplicação como um sistema multiusuário conectado.

## 8. Comportamento dos estados

A aplicação deve manter os estados consistentes:

| Estado | Cor | Comportamento |
|---|---|---|
| Livre | Verde | Pode ser selecionado e reservado. |
| Reservada | Amarelo | Já existe uma reserva; impedir nova reserva para o mesmo horário. |
| Ocupada | Vermelho | Sala em uso ou horário bloqueado; impedir nova reserva. |

Não considerar que uma reserva cancelada continua ativa. Não atualizar a disponibilidade em uma tela sem atualizar as demais partes do aplicativo.

A distinção operacional entre uma reserva futura e uma sala efetivamente ocupada deve respeitar os controles já previstos no protótipo e no projeto existente. Não inventar um processo de administração de ocupação externa.

## 9. Critérios de aceitação

A implementação deve ser conferida, no mínimo, pelos seguintes cenários:

1. **Inicialização:** abrir o aplicativo sem reservas cadastradas e verificar que Minhas Reservas apresenta o estado vazio.
2. **Reserva válida:** reservar um horário livre e verificar a confirmação, o cartão da reserva e a mudança do horário para Reservada.
3. **Conflito:** tentar reservar novamente a mesma sala, data e horário; o aplicativo deve impedir a duplicidade.
4. **Cancelamento desistido:** iniciar o cancelamento e escolher Não; a reserva deve permanecer inalterada.
5. **Cancelamento confirmado:** escolher Sim; a reserva deve desaparecer de Minhas Reservas e a disponibilidade deve ser atualizada quando a regra de tempo permitir.
6. **Reagendamento válido:** escolher um horário livre; conferir os dados da confirmação, a reserva atualizada e a disponibilidade dos horários envolvidos.
7. **Reagendamento para horário indisponível:** tentar escolher um horário Reservado ou Ocupado; o aplicativo deve manter a reserva original.
8. **Regra do horário anterior:** testar reagendamento quando o horário anterior ainda está no futuro e quando já passou. Somente o horário futuro deve voltar a ficar disponível.
9. **Filtro:** visualizar todos os horários, somente os livres e a situação sem horários disponíveis; conferir também o retorno à visualização completa.
10. **Lembrete sem alteração:** verificar o lembrete programado para 30 minutos antes.
11. **Lembrete após reagendamento:** verificar que o horário antigo não gera notificação e que o novo horário é considerado.
12. **Lembrete após cancelamento:** verificar que uma reserva cancelada antes do envio não gera notificação.
13. **Limite de 29 minutos:** reagendar quando faltarem menos de 30 minutos e verificar o envio imediato, uma única vez.
14. **Persistência:** fechar e abrir o aplicativo e verificar que as reservas continuam armazenadas.
15. **Temas:** verificar se as informações e estados continuam legíveis nos temas claro e escuro.

Registrar o resultado real de cada teste como Passou, Falhou ou Não executado. Não afirmar que um teste passou sem executá-lo.

## 10. Orientações de interface e experiência

- Priorizar uma interface simples, próxima do protótipo, sem redesenhar o produto desnecessariamente.
- Manter a tela principal organizada e permitir rolagem quando necessário.
- Usar cartões e diálogos com hierarquia visual clara.
- Manter os rótulos e textos do protótipo sempre que fizerem sentido.
- Exibir mensagens claras para sucesso, cancelamento, conflito e ausência de horários.
- Desabilitar ou impedir ações que não possam ser realizadas, em vez de permitir uma operação inválida.
- Não usar apenas cores para representar estados; combinar cor e texto.
- Não adicionar telas, funcionalidades ou integrações que não estejam descritas neste README ou no PDF.

## 11. Pendências conhecidas

1. Confirmar o limite máximo de reservas ativas por estudante.
2. Confirmar se a interpretação provisória das ações **Marcar** e **Pegar sala** corresponde exatamente ao fluxo desejado.
3. Confirmar, caso necessário, como a biblioteca informa horários ocupados por fatores externos ao aplicativo. O projeto atual não possui servidor ou sincronização para receber esses dados.

Não resolver essas pendências inventando regras. Manter o código simples e deixar claro o que depende de confirmação.

## 12. Resultado esperado

Entregar um aplicativo Android em Kotlin que reproduza a estrutura visual principal do PDF e implemente os fluxos descritos neste README, com armazenamento local persistente, prevenção de conflitos, cancelamento, reagendamento, filtro de horários e notificações locais.

A implementação deve priorizar correção das regras de negócio e consistência dos dados. Não basta reproduzir visualmente as telas: os botões e fluxos principais precisam funcionar.
