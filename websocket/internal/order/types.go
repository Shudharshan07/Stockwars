package order

import "time"

// should i change to boolean ??
type OrderType int

const Buy OrderType = 0
const Sell OrderType = 1

type Order struct {
	PlayerID  string    `json:"player_id"`
	Type      OrderType `json:"type"`
	Quantity  int       `json:"quantity"`
	Price     float64   `json:"price"`
	Timestamp time.Time `json:"timestamp"`
}

type Trade struct {
	BuyerId  string  `json:"buyer_id"`
	SellerId string  `json:"seller_id"`
	Quantity int     `json:"quantity"`
	Price    float64 `json:"price"`
}
