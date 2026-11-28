package security

import (
	"stockwars/pkg/config"

	"github.com/golang-jwt/jwt/v5"
)

type JWTService struct {
	JWTSecret string
}

func NewJWTServie() *JWTService {
	return &JWTService{
		JWTSecret: config.GetInstance().Get("JWT_SECRET"),
	}
}

func (j *JWTService) ValidateJWT(tokenString string) (string, error) {

	token, err := jwt.Parse(tokenString, func(token *jwt.Token) (interface{}, error) {
		return []byte(j.JWTSecret), nil
	})

	if err != nil || !token.Valid {
		return "", err
	}

	claims := token.Claims.(jwt.MapClaims)

	userId := claims["sub"].(string)

	return userId, nil
}
