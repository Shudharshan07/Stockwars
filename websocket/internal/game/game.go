package game

import (
	"stockwars/internal/order"
	"sync"
)

type Game struct {
	Orderbook   *order.OrderBook
	Input       chan *order.Order
	Output      chan order.Trade
	StopSignal  chan struct{}
	mu          sync.RWMutex
	Subscribers map[string]chan order.Trade
	subMu       sync.RWMutex
}

func NewGame() *Game {
	return &Game{
		Orderbook:   order.NewOrderBook(),
		Input:       make(chan *order.Order, 10000),
		Output:      make(chan order.Trade, 1000),
		StopSignal:  make(chan struct{}),
		Subscribers: make(map[string]chan order.Trade),
	}
}

func (g *Game) Start() {
	for {
		select {
		case order := <-g.Input:
			g.mu.Lock()
			trades := g.Orderbook.Process(order)
			g.mu.Unlock()
			for _, trade := range trades {
				g.Output <- trade
				g.subMu.RLock()

				for _, subChan := range g.Subscribers {
					select {
					case subChan <- trade:
					default:
					}
				}
				g.subMu.RUnlock()
			}

		case <-g.StopSignal:
			close(g.Output)
			return

		}
	}
}

func (g *Game) AddSubscriber(userId string, tradeChannel chan order.Trade) {
	g.subMu.Lock()
	defer g.subMu.Unlock()

	g.Subscribers[userId] = tradeChannel
}

func (g *Game) RemoveSubscriber(userId string) {
	g.subMu.Lock()
	defer g.subMu.Unlock()

	delete(g.Subscribers, userId)
}
