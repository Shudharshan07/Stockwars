package config

import "sync"

type Config struct {
	mu      sync.Mutex
	configs map[string]string
}

var (
	instance *Config
	once     sync.Once
)

func GetInstance() *Config {
	once.Do(func() {
		instance = &Config{
			configs: make(map[string]string),
		}
	})

	return instance
}

func (c *Config) Set(k string, v string) {
	c.mu.Lock()
	defer c.mu.Unlock()

	c.configs[k] = v
}

func (c *Config) Get(k string) string {
	c.mu.Lock()
	defer c.mu.Unlock()

	return c.configs[k]
}
