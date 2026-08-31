# Angular 14 nécessite Node 16 : le build du frontend se fait ici.
# Le binaire (dossier dist/) est ensuite servi par nginx sur le port 80.
FROM node:16-alpine AS build
WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci

COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist/bibliotheque-frontend /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
