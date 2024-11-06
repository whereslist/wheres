# Wheres - List - Setup

## Português-BR

### Sobre
Este README ensina como fazer o setup da sua máquina para usar as versões corretas do Java.

#### Java
É comum ter várias versões do Java na mesma máquina. O Wheres atualmente usa o `Java 21`. Para usar esta versão:

1. **Instale o Java 21**, caso não tenha instalado:

    ```shell
    sudo apt install openjdk-21-jdk -y
    ```

2. **Altere a versão do Java**:

    2.1 **Você pode alterar a versão do Java permanentemente no seu computador**:

    ```shell
    sudo update-java-alternatives -l # Liste as versões do Java
    ```

    ```shell
    sudo update-java-alternatives -s java-1.21.0-openjdk-amd64 # Para Java 21
    ```

    Em que `java-1.21.0-openjdk-amd64` é a versão que você viu na listagem com `-l`.

    2.2 **Ou você pode alterar apenas para a sessão atual (terminal aberto)**:

    ```shell
    sudo update-alternatives --config java
    ```

    ```shell
    sudo update-alternatives --config javac
    ```

3. **Configure o `JAVA_HOME`**.

    Há duas formas de se fazer isso:

    3.1 **A primeira forma é configurar o `JAVA_HOME` permanentemente no `.bashrc`, `.zshrc` ou `.profile`**:

    Por exemplo, edite o `.bashrc` ou `.zshrc`:

    ```shell
    nano ~/.bashrc  # Para Bash
    ```

    ```shell
    nano ~/.zshrc  # Para Zsh
    ```

    E coloque essa configuração:

    ```shell
    export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
    export PATH=$JAVA_HOME/bin:$PATH
    ```

    Por fim, persista a alteração do `.bashrc`, `.zshrc` ou `.profile` no terminal:

    ```shell
    source ~/.bashrc  # Para Bash
    ```

    ```shell
    source ~/.zshrc  # Para Zsh
    ```

    3.2 **A segunda forma é criar uma função para cada versão do Java, em que você pode alterar o `JAVA_HOME` durante a sessão do terminal**:

    Exemplo para `.bashrc`:

    ```shell
    nano ~/.bashrc  # Para Bash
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
    source ~/.bashrc  # Para Bash
    ```

    Então, quando você abrir um terminal, basta chamar a função que quiser:

    ```shell
    set_java_21
    ```