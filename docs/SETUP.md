# Wheres - List - Setup

## Português-BR

### Sobre
Este README ensina como fazer o setup da sua máquina para usar as versões corretas do Java.

#### Java (Linux OS)
O Wheres atualmente usa o `Java 21`. Para usar esta versão:

1. **Instale o Java 21**, caso não tenha instalado:

    ```shell
    sudo apt install openjdk-21-jdk -y
    ```

2. **Altere a versão do Java**:

    1. **Você pode alterar a versão do Java permanentemente no seu computador**:

        ```shell
        sudo update-java-alternatives -l # Liste as versões do Java
        ```

        ```shell
        sudo update-java-alternatives -s java-1.21.0-openjdk-amd64 # Para Java 21
        ```

        Em que `java-1.21.0-openjdk-amd64` é a versão que você viu na listagem usando `-l`.

        **(Opcional) Você também pode criar uma função para alterar a versão do Java de maneira mais fácil**:
 
        ```shell
        nano ~/.bashrc # ou ~/.zshrc
        ```

        ```shell
        alias java21='sudo update-java-alternatives -s java-1.21.0-openjdk-amd64'
        ```

        ```shell
        source ~/.bashrc  # ou ~/.zshrc
        ```
        Agora para alterar a versão do Java basta digitar no terminal:

        ```shell
        java21
        ```
   
    2. **Ou você pode alterar apenas para a sessão do terminal**:

        ```shell
        sudo update-alternatives --config java
        ```

        ```shell
        sudo update-alternatives --config javac
        ```

3. **Configure o `JAVA_HOME`**.

    1. **Você pode configurar o `JAVA_HOME` permanentemente no `.bashrc`, `.zshrc` ou `.profile`**:

        Por exemplo, edite o `.bashrc` ou `.zshrc`:

        ```shell
        source ~/.bashrc  # ou ~/.zshrc
        ```

        E coloque essa configuração:

        ```shell
        export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
        export PATH=$JAVA_HOME/bin:$PATH
        ```

        Por fim, persista a alteração do `.bashrc` ou `.zshrc` no terminal:

        ```shell
        source ~/.bashrc  # ou ~/.zshrc
        ```

    2. **Ou você pode criar uma função para cada versão do Java, em que você altera o `JAVA_HOME` durante a sessão do terminal**:

        Exemplo para `.bashrc`:

        ```shell
        nano ~/.bashrc # ou ~/.zshrc
        ```

        ```shell
        # java configuration
        function set_java_11 {
            export JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64
            export PATH=$JAVA_HOME/bin:$PATH
        }

        function set_java_21 {
            export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
            export PATH=$JAVA_HOME/bin:$PATH
        }
        ```

        ```shell
        source ~/.bashrc  # ou ~/.zshrc
        ```

        Então, quando você abrir um terminal, basta chamar a função que quiser:

        ```shell
        set_java_21
        ```

#### Maven (Linux OS)

Instalar o Maven via terminal usando o comando `sudo apt install maven` geralmente instala a versão que está disponível nos repositórios do sistema. Essa versão pode não ser a mais recente, pois os repositórios das distribuições tendem a atualizar com menor frequência.

1. **Você pode baixar diretamente do site oficial para obter a versão mais atual do Maven**:

    1. **Acesse [Apache Maven Download](https://maven.apache.org/download.cgi) e baixe a versão mais recente manualmente**.

        Atenção: Faça o download na pasta `home` do seu usuário.

    2. **Extrair e configurar o Maven manualmente**: 

        ```shell
        tar -xvzf apache-maven-x.y.z-bin.tar.gz
        ```
        
        ```shell
        sudo mv apache-maven-x.y.z /opt/maven
        ```

    3. **Adicionar as variáveis de ambiente**:

        Depois de baixar o arquivo `.tar.gz`, extraia e configure o `M2_HOME` e `PATH` no `.bashrc` ou `.zshrc`.

        Exemplo para Bash:
        
        ```shell
        source ~/.bashrc  # ou ~/.zshrc
        ```

        ```shell
        export M2_HOME=/opt/maven
        ```
        
        ```shell
        export PATH=$M2_HOME/bin:$PATH
        ```
        
        ```shell
        source ~/.bashrc  # ou ~/.zshrc
        ```
        
        Assim, você garante que está usando a versão mais atual do Maven diretamente da Apache.

2. **Ou você pode instalar direto pelo terminal, sem garantia de ter a versão mais atual**:

    ```shell
    sudo apt update
    ```

    ```shell
    sudo apt install maven -y
    ```
