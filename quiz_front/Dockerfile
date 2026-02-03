FROM node:20

WORKDIR /app

# Copy package files
COPY package*.json ./

# Install all dependencies, including dev
RUN npm install --include=dev

# Copy the rest of the app
COPY . .

# Expose Vite port
EXPOSE 5173

# Start Vite with host binding
CMD ["npx", "vite", "--host", "0.0.0.0"]
