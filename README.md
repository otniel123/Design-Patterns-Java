# Patterns Training API

API SpringBoot simples para você praticar os 10 Design Patterns abaixo.
O código foi escrito propositalmente "feio" (switch-cases, código duplicado, classes com 12 setters, chamadas hardcoded) para te dar **oportunidades claras** de aplicar cada padrão.

## Como rodar

```bash
./mvnw spring-boot:run
# ou
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`. Já vem com 4 produtos e 3 clientes carregados.

## Endpoints principais

| Método | Path                       | O que faz                          |
|--------|----------------------------|------------------------------------|
| GET    | `/products`                | Lista produtos                     |
| POST   | `/products`                | Cria produto                       |
| GET    | `/customers`               | Lista clientes                     |
| POST   | `/customers`               | Cria cliente                       |
| POST   | `/orders`                  | Cria pedido                        |
| GET    | `/orders/{id}`             | Busca pedido                       |
| POST   | `/orders/{id}/pay`         | Paga pedido                        |
| POST   | `/orders/{id}/ship`        | Despacha pedido                    |
| POST   | `/orders/{id}/cancel`      | Cancela pedido                     |
| POST   | `/orders/{id}/refund`      | Reembolsa pedido                   |
| GET    | `/shipping/quote`          | Calcula frete (teste de cache/Proxy) |
| POST   | `/notifications`           | Envia notificação                  |

### Exemplo de pedido

```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 2,
    "items": [
      {"productId": 1, "quantity": 1},
      {"productId": 3, "quantity": 2}
    ],
    "shippingType": "SEDEX",
    "paymentMethod": "PIX",
    "shippingAddress": "Rua B, 200",
    "couponCode": "BLACKFRIDAY"
  }'
```

### Exemplo de pagamento

```bash
curl -X POST http://localhost:8080/orders/1/pay \
  -H "Content-Type: application/json" \
  -d '{
    "method": "CREDIT_CARD",
    "amount": 4500.00,
    "cardNumber": "4111111111111111",
    "cardHolder": "BRUNO COSTA",
    "cvv": "123"
  }'
```

---

## Mapa das oportunidades de cada padrão

Os comentários nos arquivos já apontam os pontos exatos. Aqui está o resumo:

### 1. Strategy
- **`PaymentService`** → o switch por `method` (CREDIT_CARD/PIX/BOLETO) deve virar `PaymentStrategy`.
- **`ShippingService`** → o switch por `type` (PAC/SEDEX/EXPRESS/INTERNATIONAL) deve virar `ShippingStrategy`.
- **`OrderService.placeOrder`** → o `if/else` de desconto por tier (REGULAR/PREMIUM/VIP) deve virar `DiscountStrategy`. Cupons também (`CouponStrategy`).

### 2. Observer
- **`OrderService`** publica eventos toda vez que algo acontece (criado, pago, despachado, cancelado, reembolsado). Hoje chama `notificationService.notifyAll(...)` direto.
  - Crie `OrderEventPublisher` + observers: `EmailNotifier`, `SmsNotifier`, `PushNotifier`, `AuditLogger`, `StockReplenishObserver`.

### 3. Decorator
- **`NotificationService`** → envolver um `Notifier` base com decoradores: `LoggingNotifier`, `RetryNotifier`, `EncryptedNotifier`, `RateLimitedNotifier`.

### 4. Proxy
- **`CorreiosClient`** → cada chamada tem 800ms de latência. Crie um `CachingCorreiosProxy` que implementa a mesma interface e cacheia respostas em memória por X minutos.
- Bônus: `AuditingPaymentStrategyProxy` que registra toda transação.

### 5. Template Method
- **`OrderService.placeOrder`** → o fluxo "validar → calcular subtotal → aplicar desconto → calcular frete → calcular imposto → persistir → notificar" é igual para todos, mas:
  - `PHYSICAL`: decrementa estoque, calcula frete.
  - `DIGITAL`: frete zero, sem estoque, libera download.
  - `SUBSCRIPTION`: cria recorrência, sem frete.
  - Crie `OrderProcessor` abstrato + `PhysicalOrderProcessor`, `DigitalOrderProcessor`, `SubscriptionOrderProcessor`.

### 6. Builder
- **`Order`** tem 14 campos e está sendo construído com 14 setters no `OrderService`. Crie um `Order.Builder` fluente. Bônus: `StepBuilder` com etapas obrigatórias (`customer().items().shipping().payment().build()`).

### 7. Factory Method
- **`PaymentService`** → crie `PaymentStrategyFactory.create(method)` para devolver a strategy correta.
- **`NotificationService`** → crie `NotifierFactory.create(channel)`.
- **`ShippingService`** → crie `ShippingStrategyFactory.create(type)`.

### 8. Command
- **`OrderService`** → transforme cada operação em um Command: `PlaceOrderCommand`, `CancelOrderCommand`, `ShipOrderCommand`, `RefundOrderCommand`. Cada Command com `execute()` e `undo()`.
- Bônus: um `CommandHistory` que mantém pilha para `undo`/`redo`.

### 9. Singleton
- **`SystemConfiguration`** → hoje é bean Spring (singleton implícito via DI). Refatore para Singleton clássico: construtor privado, `getInstance()`, thread-safe. Acesse via `SystemConfiguration.getInstance().getTaxRate()`. Bônus: implemente com enum singleton.

### 10. Adapter
- **`LegacyDhlSystem`** tem interface incompatível: usa gramas, código de país, devolve string `"USD:32.50"`. Crie um `InternationalShippingAdapter` que implementa a mesma interface da sua `ShippingStrategy` e por trás traduz/parseia tudo.

---

## Sugestão de ordem para treinar

Do mais simples para o mais avançado:

1. **Singleton** – refatorar `SystemConfiguration`.
2. **Builder** – montar `Order`.
3. **Strategy** – começar pelo desconto (mais simples), depois frete, depois pagamento.
4. **Factory Method** – plug nas Strategies que você criou.
5. **Adapter** – `LegacyDhlSystem` → `ShippingStrategy`.
6. **Decorator** – decoradores do Notifier.
7. **Proxy** – cache do `CorreiosClient`.
8. **Observer** – eventos do `OrderService`.
9. **Template Method** – tipos de `OrderProcessor`.
10. **Command** – operações do pedido.

Boa prática!
