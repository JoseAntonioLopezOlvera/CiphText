import numpy as np
from itertools import chain
def GetHuffmanCodes(HuffmanCodestxt):
    lineas = HuffmanCodestxt.strip().split('\n')
    simbolos = []
    codigos_huffman = []
    for linea in lineas:
        partes = linea.split('\t')
        simbolos.append(partes[0])
        codigos_huffman_str = ''.join(map(str, eval(partes[1])))
        codigos_huffman.append(codigos_huffman_str)
    busq = 'JMP'
    if busq in simbolos:
        index = simbolos.index(busq)
        simbolos[index] = '\n'

    busq = 'ESP'
    if busq in simbolos:
        index = simbolos.index(busq)
        simbolos[index] = ' '
    print('AQUI ESTAMOOOOOS: ',simbolos)
    return simbolos,codigos_huffman


def LFSR(MensajeStr):
    SecuenciaCifrante = [131,48,47,1]
    semilla = [1,0,0,1,1,1,0,1,0,1,0,1,1,1,0,1,0,1,1,0,1,1,1,0,1,0,0,0,1,1,1,0,0,0,0,0,0,0,1,0,0,1,1,0,1,0,0,0,0,1,1,0,0,1,1,1,0,1,0,1,0,1,1,1,0,1,0,1,1,0,1,1,1,0,1,0,0,0,1,1,1,0,0,0,0,0,0,0,1,0,0,1,1,0,1,0,0,0,0,1,1,0,0,1,1,1,0,1,0,1,0,1,1,1,0,1,0,1,1,0,1,0,1,1,1,0,0,0,1,0,1]
    MensajeOk = ''

    for char in MensajeStr:
        if char != '\n':
            MensajeOk += char
    Mensaje = [int(bit) for bit in MensajeOk]
    mensajeCifrado = ''
    for j in range(len(Mensaje)):#tamaño del lfsr
            salida = 0
            for i in range(len(SecuenciaCifrante)):
                salida ^= semilla[SecuenciaCifrante[i]-1]
            bitCifrado = salida ^ Mensaje[j]
#             print(f'{salida} XOR {Mensaje[j]} = {bitCifrado}')
            mensajeCifrado += str(bitCifrado)
            semilla.pop()
            semilla.insert(0,salida)
    return mensajeCifrado


def CodificarMensaje(Mensaje,simbolos,codigos_huffman):
    MsjCodificado = []
    for char in Mensaje:
        for evento,codigo in zip(simbolos,codigos_huffman):
            if(char == evento):
                MsjCodificado.append(codigo)
    MsjCodificado = ''.join(MsjCodificado)
    return MsjCodificado



def CodificacionYCifrado(CodigosHuffman,MensajeUser):
    Simbolo,Codigo = GetHuffmanCodes(CodigosHuffman)
    print('Mostrando desde codificacion y cifrado')
    MensajeCodificado = CodificarMensaje(MensajeUser,Simbolo,Codigo)
    MensajeCifrado = LFSR(MensajeCodificado)
    MensajeASCII = binary_to_ascii(MensajeCifrado)
    return MensajeASCII



def DecodificarMsj(MensajeCodificado, CodigosHuffman, Evento):
    CodigoRecuperado = ''
    MensajeRecuperado = ''
    for caracter in MensajeCodificado:
        CodigoRecuperado += caracter
        if CodigoRecuperado in CodigosHuffman:
            indice = CodigosHuffman.index(CodigoRecuperado)
            MensajeRecuperado += Evento[indice]
            CodigoRecuperado = ''
#     print('Recuperado = ',CodigoRecuperado)
    return MensajeRecuperado


def binary_to_ascii(binary_sequence):
    # Asegurarse de que la longitud de la secuencia sea un múltiplo de 8
    print('SecuenciaOriginal1: ',binary_sequence)
    if len(binary_sequence) % 8 != 0:
        padding_length = 8 - (len(binary_sequence) % 8)
        binary_sequence += '0' * padding_length
    print('TeoricoOriginal1:',binary_sequence)
    # Dividir la secuencia en secuencias de 8 bits
    chunks = [binary_sequence[i:i+8] for i in range(0, len(binary_sequence), 8)]

    # Convertir cada secuencia de 8 bits en un carácter ASCII
    ascii_chars = [chr(int(chunk, 2)) for chunk in chunks]

    # Unir los caracteres ASCII en una cadena
    ascii_string = ''.join(ascii_chars)

    return ascii_string

def ascii_to_binary(ascii_string):
    ascii_string = ascii_string[:-1]
    # Convertir cada carácter ASCII en su representación binaria de 8 bits
    binary_sequence = ''.join(format(ord(char), '08b') for char in ascii_string)
    print('SecuenciaOriginal2: ',binary_sequence)
    return binary_sequence

def Decoder(CodigosHuffman,Mensaje):
    print('Mostrando desde la Reconstruccion')
    Simbolo,Codigo = GetHuffmanCodes(CodigosHuffman)
    MensajeRecuperado = ascii_to_binary(Mensaje)
    AuxDecoded = LFSR(MensajeRecuperado)
    Decodificado = DecodificarMsj(AuxDecoded,Codigo,Simbolo)
    print('Mensaje reconstruido ASCII: ', Decodificado)
    return Decodificado


