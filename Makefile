SHELL := pwsh

.PHONY: build test frontend dev up down terraform-check helm-check

build:
	mvn -B -ntp -DskipTests package

test:
	mvn -B -ntp test

frontend:
	npm run build --prefix frontend

dev:
	npm start --prefix frontend

up:
	docker compose up --build

down:
	docker compose down

terraform-check:
	terraform -chdir=terraform/aws fmt -check -recursive
	terraform -chdir=terraform/aws validate

helm-check:
	helm lint helm/travelbooking
	helm template travelbooking helm/travelbooking --namespace travelbooking
