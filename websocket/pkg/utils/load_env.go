package utils

import (
	"bufio"
	"os"
	"stockwars/pkg/config"
	"strings"
)

func LoadEnv() error {
	config := config.GetInstance()

	file, err := os.Open(".env")
	if err != nil {
		return err
	}
	defer file.Close()

	s := bufio.NewScanner(file)

	for s.Scan() {
		line := s.Text()
		if len(line) < 3 || line[0] == '#' {
			continue
		}

		vals := strings.SplitN(line, "=", 2)

		if len(vals) == 2 {

			err := os.Setenv(vals[0], vals[1])

			if err == nil {
				config.Set(vals[0], vals[1])
			}
		}
	}

	return nil
}
