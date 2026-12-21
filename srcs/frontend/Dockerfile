# Usamos una imagen de Node.js versión 20 basada en Alpine
FROM node:22-alpine

WORKDIR /app

COPY package*.json ./

# Instalamos las dependencias
RUN npm install

# Copiamos el resto de tu código
COPY . .

# Compilamos el bundle de producción
RUN npm run build

# Exponemos el puerto de Vite
EXPOSE 5173

# Servimos el build de producción
CMD ["npm", "run", "preview", "--", "--host", "--port", "5173"]